import { Component, OnDestroy, OnInit, TemplateRef, ViewChild } from '@angular/core';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';

@Component({
  selector: 'app-auth',
  templateUrl: './auth.component.html',
  styleUrl: './auth.component.scss',
  standalone: false
})
export class AuthComponent implements OnInit, OnDestroy {
  @ViewChild('registerModal') registerModal: TemplateRef<any>;

  constructor(private modalService: NgbModal) { }

  ngOnInit() {}

  openRegister() {
    this.modalService.open(this.registerModal, { ariaLabelledBy: 'modal-basic-title' });
  }

  ngOnDestroy() {
    if (this.modalService) {
      this.modalService.dismissAll();
    }
  }
}
