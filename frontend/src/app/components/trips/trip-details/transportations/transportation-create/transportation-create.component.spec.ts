import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TransportationCreateComponent } from './transportation-create.component';

describe('TransportationCreateComponent', () => {
  let component: TransportationCreateComponent;
  let fixture: ComponentFixture<TransportationCreateComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TransportationCreateComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(TransportationCreateComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
