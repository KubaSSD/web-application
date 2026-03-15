import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddEventToCalendar } from './add-event';

describe('AddEvent', () => {
  let component: AddEventToCalendar;
  let fixture: ComponentFixture<AddEventToCalendar>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AddEventToCalendar]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AddEventToCalendar);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
