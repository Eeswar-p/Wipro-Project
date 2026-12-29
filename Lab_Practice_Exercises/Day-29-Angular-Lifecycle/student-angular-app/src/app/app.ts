import { Component, OnInit, AfterViewInit, OnDestroy, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { Header } from './components/header/header';
import { Footer } from './components/footer/footer';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, Header, Footer],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App implements OnInit, AfterViewInit, OnDestroy {
  logs = signal<string[]>([]);
  counter = signal(0);

  private addLog(hook: string) {
    const entry = `[${new Date().toLocaleTimeString()}] ${hook}`;
    console.log(entry);
    this.logs.update((prev) => [...prev, entry]);
  }

  ngOnInit() {
    this.addLog('ngOnInit called');
  }

  ngAfterViewInit() {
    this.addLog('ngAfterViewInit called');
  }

  ngOnDestroy() {
    console.log('ngOnDestroy called');
  }

  increment() {
    this.counter.update((c) => c + 1);
    this.addLog(`State updated: counter = ${this.counter()}`);
  }
}
