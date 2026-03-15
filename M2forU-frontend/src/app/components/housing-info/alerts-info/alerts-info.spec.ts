import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AlertsList } from './alerts-info';

describe('AlertsInfo', () => {
  let component: AlertsList;
  let fixture: ComponentFixture<AlertsList>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AlertsList]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AlertsList);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
