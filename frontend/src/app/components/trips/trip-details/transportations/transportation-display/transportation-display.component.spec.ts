import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TransportationDisplayComponent } from './transportation-display.component';

describe('TransportationDisplayComponent', () => {
  let component: TransportationDisplayComponent;
  let fixture: ComponentFixture<TransportationDisplayComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TransportationDisplayComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(TransportationDisplayComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
