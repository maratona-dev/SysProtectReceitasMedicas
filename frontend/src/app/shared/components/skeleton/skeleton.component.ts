import { Component, input } from '@angular/core';

@Component({
  selector: 'app-skeleton',
  imports: [],
  template: `<div class="skeleton" [class.skeleton--circle]="circle()" [style.width.%]="width()" [style.height.px]="height()" aria-hidden="true"></div>`,
  styles: [],
})
export class SkeletonComponent {
  readonly circle = input<boolean>(false);
  readonly width = input<number>(100);
  readonly height = input<number>(24);
}
