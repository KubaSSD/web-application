import { ComponentFixture, TestBed } from '@angular/core/testing';

import { FlatHistory } from './flat-history';

describe('FlatHistory', () => {
  let component: FlatHistory;
  let fixture: ComponentFixture<FlatHistory>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [FlatHistory]
    })
    .compileComponents();

    fixture = TestBed.createComponent(FlatHistory);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
