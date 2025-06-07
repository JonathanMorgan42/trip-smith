import { ComponentFixture, TestBed } from '@angular/core/testing';

import { InviteControlComponent } from './invite-control.component';

describe('InviteControlComponent', () => {
  let component: InviteControlComponent;
  let fixture: ComponentFixture<InviteControlComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [InviteControlComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(InviteControlComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
