import { Component, signal } from '@angular/core';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { Main } from './components/main/main';
import { Menu } from './components/menu/menu';

@Component({
  selector: 'app-root',
  imports: [FontAwesomeModule, Main, Menu],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
}
