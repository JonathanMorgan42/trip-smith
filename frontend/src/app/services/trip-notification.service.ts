import { Injectable } from '@angular/core';
import { Client } from '@stomp/stompjs';
import { Observable, Subject } from 'rxjs';
import { UserService } from './user.service';
import { Globals } from '../global/globals';
import { TripNotification } from '../dtos/TripNotification';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class TripNotificationService {
  private stompClient: Client | null = null;
  private readonly _notifications: Subject<TripNotification> = new Subject();
  private tripId?: number;

  private readonly WS_URL = `${environment.wsProtocol}://${this.global.hostUri}ws`;

  constructor(
    private readonly userService: UserService,
    private readonly global: Globals,
  ) {}

  connect(): void {
    if (this.stompClient && this.stompClient.connected) return;

    this.stompClient = new Client({
      brokerURL: this.WS_URL,
      reconnectDelay: 5000,
      connectHeaders: {
        Authorization: 'Bearer ' + this.userService.getToken(),
      },
      onConnect: () => {
        console.log('WebSocket connected');
        this.subscribeToTopic(this.tripId);
      },
      onStompError: frame => {
        console.error('STOMP error', frame);
      },
      onWebSocketError: event => {
        console.error('WebSocket error', event);
      },
    });

    this.stompClient.activate();
  }

  disconnect(): void {
    this.stompClient?.deactivate();
    this._notifications.next(null);
    this.tripId = undefined;
    this.stompClient = null;
  }

  subscribeToTrip(tripId: number): Observable<TripNotification> {
    this.tripId = tripId;
    if (this.stompClient?.connected) {
      this.subscribeToTopic(tripId);
    }
    if (!this.stompClient) {
      this.connect();
    }

    return this._notifications.asObservable();
  }

  notifications(): Observable<TripNotification> {
    return this._notifications.asObservable();
  }

  private subscribeToTopic(tripId: number): void {
    this.stompClient?.subscribe(`/topic/trip.${tripId}`, message => {
      const payload = JSON.parse(message.body);
      this._notifications?.next(payload);
    });
  }
}
