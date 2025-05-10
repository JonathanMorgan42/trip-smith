import { Component, OnInit } from '@angular/core';
import { UserService } from '../../services/user.service';

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.scss'],
  standalone: false,
})
export class HomeComponent implements OnInit {
  text: string;

  constructor(public userService: UserService) {}

  ngOnInit() {
    this.initName();
  }

  initName() {
    return this.userService.getName().subscribe({
      next: (name: string) => {
        this.text = 'hello, ' + name + '!';
      },
      error: error => {
        this.text = "Error: Failed to fetch user's name";
      },
    });
  }
}
