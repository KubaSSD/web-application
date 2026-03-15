import { ComponentFixture, TestBed } from '@angular/core/testing';

import { UpcomingPayments } from './upcomings-payments';

describe('UpcomingsPayments', () => {
  let component: UpcomingPayments;
  let fixture: ComponentFixture<UpcomingPayments>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [UpcomingPayments]
    })
    .compileComponents();

    fixture = TestBed.createComponent(UpcomingPayments);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
