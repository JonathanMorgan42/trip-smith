import { Component, ElementRef, Inject, Input, OnDestroy, OnInit, ViewChild } from '@angular/core';
import {
  MAT_DIALOG_DATA,
  MatDialogActions,
  MatDialogClose,
  MatDialogContent,
  MatDialogTitle,
} from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { NgForOf, NgIf } from '@angular/common';
import { MatIcon } from '@angular/material/icon';
import { Observable, Subscription } from 'rxjs';
import { ToastrService } from 'ngx-toastr';
import { saveAs } from 'file-saver';
import { DeleteConfirmationModalComponent } from '../../delete-confirmation-modal/delete-confirmation-modal.component';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { HttpErrorHandler } from '../../../shared/http-error-handler.service';
import { TripNotificationService } from '../../../services/trip-notification.service';
import { TripNotificationTarget, TripNotificationType } from '../../../dtos/TripNotification';

@Component({
  selector: 'app-documents-dialog',
  imports: [
    MatDialogTitle,
    MatDialogContent,
    MatDialogActions,
    MatDialogClose,
    MatButtonModule,
    NgForOf,
    MatIcon,
    NgIf,
  ],
  templateUrl: './documents-dialog.component.html',
  styleUrl: './documents-dialog.component.scss',
  standalone: true,
})
export class DocumentsDialogComponent implements OnInit, OnDestroy {
  docs: string[] = null;
  loaded: boolean = false;

  @Input() title = 'Documents of Trip';
  @Input() uploadFunction: (file: File) => Observable<{ progress: number; complete: boolean }>;
  @Input() downloadFunction: (fileName: string) => Observable<Blob>;
  @Input() listFunction: () => Observable<string[]>;
  @Input() deleteFunction: (fileName: string) => Observable<void>;
  @ViewChild('fileInput') fileInput!: ElementRef<HTMLInputElement>;
  isDragOver = false;
  selectedFile: File | null = null;
  uploadProgress? = undefined;
  notificationSubscription?: Subscription;

  constructor(
    @Inject(MAT_DIALOG_DATA) data: any,
    private readonly toast: ToastrService,
    private readonly modalService: NgbModal,
    private readonly errorHandler: HttpErrorHandler,
    private readonly notificationService: TripNotificationService,
  ) {
    this.uploadFunction = data.uploadFunction;
    this.downloadFunction = data.downloadFunction;
    this.listFunction = data.listFunction;
    this.deleteFunction = data.deleteFunction;
    this.listFiles();
  }

  ngOnDestroy(): void {
    console.log('destroyed');
    this.notificationSubscription?.unsubscribe();
  }

  ngOnInit(): void {
    console.log('called');
    this.notificationSubscription = this.notificationService
      .notifications()
      .subscribe(notification => {
        if (notification.target === TripNotificationTarget.DOCUMENT) {
          if (
            notification.type === TripNotificationType.CREATE ||
            notification.type === TripNotificationType.DELETE
          ) {
            this.listFiles();
          }
        }
      });
  }

  onDragOver(event: DragEvent) {
    event.preventDefault();
    this.isDragOver = true;
  }

  onDragLeave() {
    this.isDragOver = false;
  }

  onDrop(event: DragEvent) {
    event.preventDefault();
    this.isDragOver = false;
    const files = event.dataTransfer?.files;
    if (files && files.length > 0) {
      this.handleFile(files[0]);
    }
  }

  onFileChange(event: Event) {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      this.handleFile(input.files[0]);
      input.value = '';
    }
  }

  uploadFile() {
    if (!this.selectedFile) {
      return;
    }

    this.uploadFunction(this.selectedFile).subscribe({
      next: event => {
        this.uploadProgress = event.progress;
        if (event.complete) {
          this.uploadProgress = undefined;
          this.selectedFile = undefined;
          this.listFiles();
          this.toast.success('File Uploaded successfully');
        }
      },
      error: err => {
        this.uploadProgress = undefined;

        this.errorHandler.handleError('File upload failed', err);
      },
    });
  }

  downloadFile(name: string) {
    this.downloadFunction(name).subscribe({
      next: blob => {
        saveAs(blob, name);
        this.toast.success('File downloaded successfully');
      },
      error: err => {
        this.errorHandler.handleError('File download failed', err);
      },
    });
  }

  listFiles() {
    this.loaded = false;
    this.listFunction().subscribe({
      next: files => {
        this.docs = files;
        this.loaded = true;
        console.log('Files listed successfully', files);
      },
      error: err => {
        this.loaded = true;
        this.errorHandler.handleError('Files listing failed', err);
      },
    });
  }

  deleteFile(name: string) {
    const ref = this.modalService.open(DeleteConfirmationModalComponent);
    ref.componentInstance.message = 'Are you sure you want to delete this document?';

    ref.result.then(result => {
      if (result === 'delete') {
        this.deleteFunction(name).subscribe({
          next: () => {
            this.listFiles();
            this.toast.success('File deleted successfully');
          },
          error: err => {
            this.errorHandler.handleError('File deletion failed', err);
          },
        });
      }
    });
  }

  private handleFile(file: File) {
    this.selectedFile = file;
  }

  triggerFileInput() {
    if (!this.selectedFile) {
      this.fileInput.nativeElement.click();
    }
  }

  removeSelectedFile() {
    this.selectedFile = null;
  }
}
