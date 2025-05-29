import { ToastrService } from 'ngx-toastr';
import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root',
})
export class HttpErrorHandler {
  constructor(private toastr: ToastrService) {}

  public handleError(prefix: string, error: any) {
    console.error(prefix, error);
    if (error.status === 0) {
      this.toastr.error('Server is not available');
    } else {
      // this.toastr.error(error.error.message, `${prefix}: ${error.error.title}`);
      this.toastr.error(error.error.message, `${prefix}`);
    }
  }
}
