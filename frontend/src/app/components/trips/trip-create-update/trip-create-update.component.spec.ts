import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TripCreateUpdateComponent } from './trip-create-update.component';

describe('TripCreateUpdateComponent', () => {
  let component: TripCreateUpdateComponent;
  let fixture: ComponentFixture<TripCreateUpdateComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TripCreateUpdateComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(TripCreateUpdateComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
