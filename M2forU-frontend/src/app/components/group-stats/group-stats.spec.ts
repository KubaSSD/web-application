import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GroupStats } from './group-stats';

describe('GroupStats', () => {
  let component: GroupStats;
  let fixture: ComponentFixture<GroupStats>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [GroupStats]
    })
    .compileComponents();

    fixture = TestBed.createComponent(GroupStats);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
