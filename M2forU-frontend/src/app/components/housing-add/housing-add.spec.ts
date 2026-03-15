import { ComponentFixture, TestBed } from '@angular/core/testing';

import { HousingAdd } from './housing-add';

describe('HousingAdd', () => {
  let component: HousingAdd;
  let fixture: ComponentFixture<HousingAdd>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HousingAdd]
    })
    .compileComponents();

    fixture = TestBed.createComponent(HousingAdd);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
