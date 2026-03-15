import { ComponentFixture, TestBed } from '@angular/core/testing';

import { HousingTenantInfo } from './housing-tenant-info';

describe('HousingTenantInfo', () => {
  let component: HousingTenantInfo;
  let fixture: ComponentFixture<HousingTenantInfo>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HousingTenantInfo]
    })
    .compileComponents();

    fixture = TestBed.createComponent(HousingTenantInfo);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
