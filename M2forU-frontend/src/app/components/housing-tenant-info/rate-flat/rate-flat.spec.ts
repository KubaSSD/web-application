import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RateFlat } from './rate-flat';

describe('RateFlat', () => {
  let component: RateFlat;
  let fixture: ComponentFixture<RateFlat>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RateFlat]
    })
    .compileComponents();

    fixture = TestBed.createComponent(RateFlat);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
