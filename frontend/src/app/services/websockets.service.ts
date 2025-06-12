import { Injectable } from '@angular/core';
import { Client } from '@stomp/stompjs';
import { Observable, Subject } from 'rxjs';
import { UserService } from './user.service';
import { CsrfService } from './csrf.service';

@Injectable({
  providedIn: 'root',
})
export class WebSocketService {
  private stompClient: Client | null = null;
  private messageSubjects: Map<string, Subject<any>> = new Map();

  private readonly WS_URL = 'ws://localhost:8080/ws'; // use ws:// instead of http://

  constructor(
    private readonly userService: UserService,
    private readonly csrfService: CsrfService,
  ) {}

  connect(): void {
    this.csrfService.getCsrfToken().subscribe(resp => {
      if (this.stompClient && this.stompClient.connected) return;

      this.stompClient = new Client({
        brokerURL: this.WS_URL,
        reconnectDelay: 5000,
        connectHeaders: {
          Authorization: 'Bearer ' + this.userService.getToken(),
          [resp?.headerName]: resp?.token ?? '',
        },
        onConnect: () => {
          console.log('WebSocket connected');
          this.messageSubjects.forEach((_, topic) => this.subscribeToTopic(topic));
        },
        onStompError: frame => {
          console.error('STOMP error', frame);
        },
        onWebSocketError: event => {
          console.error('WebSocket error', event);
        },
      });

      this.stompClient.activate();
    });
  }

  disconnect(): void {
    this.stompClient?.deactivate();
  }

  subscribe<T = any>(topic: string): Observable<T> {
    if (!this.stompClient) {
      this.connect();
    }

    if (!this.messageSubjects.has(topic)) {
      const subject = new Subject<T>();
      this.messageSubjects.set(topic, subject);
      if (this.stompClient?.connected) {
        this.subscribeToTopic(topic);
      }
    }

    return this.messageSubjects.get(topic)!.asObservable();
  }

  private subscribeToTopic(topic: string): void {
    this.stompClient?.subscribe(topic, message => {
      const payload = JSON.parse(message.body);
      const subject = this.messageSubjects.get(topic);
      subject?.next(payload);
    });
  }
}
