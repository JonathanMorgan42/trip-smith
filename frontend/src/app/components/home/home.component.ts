import { Component, OnInit } from '@angular/core';
import { AuthService } from '../../services/auth.service';
import { UserService } from '../../services/user.service';

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.scss'],
  standalone: false,
})
export class HomeComponent implements OnInit {
  text: string;

  constructor(
    public authService: AuthService,
    public userService: UserService,
  ) {}

  ngOnInit() {
    this.initUsername();
  }

  initUsername() {
    return this.userService.getUsername().subscribe({
      next: (username: string) => {
        this.text = 'hello, ' + username + '!';
      },
      error: error => {
        this.text = 'Error: Failed to fetch username';
      },
    });
  }
}
