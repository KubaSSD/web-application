import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AppChart } from './chart';

describe('Chart', () => {
  let component: AppChart;
  let fixture: ComponentFixture<AppChart>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AppChart]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AppChart);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
