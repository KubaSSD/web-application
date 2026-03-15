import { ComponentFixture, TestBed } from '@angular/core/testing';

import { HousingInfo } from './housing-info';

describe('HousingInfo', () => {
  let component: HousingInfo;
  let fixture: ComponentFixture<HousingInfo>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HousingInfo]
    })
    .compileComponents();

    fixture = TestBed.createComponent(HousingInfo);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
