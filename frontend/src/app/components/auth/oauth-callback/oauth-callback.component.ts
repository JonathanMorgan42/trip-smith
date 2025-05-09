// src/app/components/oauth-callback/oauth-callback.component.ts
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { UserService } from '../../../services/user.service';

@Component({
  selector: 'app-oauth-callback',
  templateUrl: './oauth-callback.component.html',
})
export class OAuthCallbackComponent implements OnInit {
  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private userService: UserService,
  ) {}

  ngOnInit(): void {
    this.route.queryParams.subscribe(params => {
      const token = params['token'];
      const error = params['error'];

      if (error) {
        console.error('OAuth Error from redirect:', params['message'] || error);
        this.router.navigate(['/login'], {
          queryParams: { error: 'oauth_login_failed' },
          replaceUrl: true,
        });
        return;
      }

      if (token) {
        console.log('Token successfully received from query parameter.');
        this.userService.setToken(token);

        this.router.navigate(['/'], { replaceUrl: true });
      } else {
        console.error('Authentication successful, but no token found in query parameters.');
        this.router.navigate(['/login'], {
          queryParams: { error: 'token_missing_after_oauth' },
          replaceUrl: true,
        });
      }
    });
  }
}
