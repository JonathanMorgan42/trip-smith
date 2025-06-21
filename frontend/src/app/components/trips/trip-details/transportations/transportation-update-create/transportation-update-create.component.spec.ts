import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TransportationUpdateCreateComponent } from './transportation-update-create.component';

describe('TransportationUpdateCreateComponent', () => {
  let component: TransportationUpdateCreateComponent;
  let fixture: ComponentFixture<TransportationUpdateCreateComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TransportationUpdateCreateComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(TransportationUpdateCreateComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
