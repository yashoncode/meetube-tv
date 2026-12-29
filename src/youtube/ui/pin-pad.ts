// Entering a PIN (api/pins.ts): over everything, the player too, with the profile's picture, a dot for each digit and
// the digits as buttons. The arrows and OK press them, a remote's number keys enter them at once; Back leaves. The
// last digit entered hands the PIN over. Styled by the theme (by-pin, on the app's questions' look).

import { fitImg, h, setShown, setSrc, setText, toggleClass } from '../core/dom.js';
import { digit, KEY } from '../core/keys.js';
import { PIN_DIGITS } from '../api/pins.js';
import { icon } from './icons.js';
import { Pills } from './pills.js';

export interface PinAsk {
    title: string;
    subtitle: string;
    /** '' none */
    picture: string;
    /** The PIN was entered: what was wrong with it ('' nothing: the pad was closed or asks something else now) */
    entered: (pin: string) => string;
    /** Back pressed (the pad is closed) */
    back: () => void;
}

var COLUMNS = 3;

export class PinPad {
    el: HTMLElement;
    private pills = new Pills('by-pin-key--focused');
    private ask: PinAsk | null = null;
    private pin = '';
    private dots: HTMLElement[] = [];
    private line: HTMLElement | null = null;
    private picture: HTMLImageElement | null = null;

    constructor(parent: HTMLElement) {
        this.el = h('div', 'by-question by-pin');
        setShown(this.el, false);
        parent.appendChild(this.el);
    }

    get shown(): boolean {
        return !!this.ask;
    }

    open(ask: PinAsk): void {
        var self = this;
        this.ask = ask;
        this.pin = '';
        this.el.innerHTML = '';
        this.picture = this.el.appendChild(fitImg('by-settings-picture by-question-round'));
        this.el.appendChild(h('div', 'by-settings-heading', ask.title));
        this.line = this.el.appendChild(h('div', 'by-settings-summary')) as HTMLElement;
        var dots = this.el.appendChild(h('div', 'by-pin-dots')) as HTMLElement;
        this.dots = [];
        for (var i = 0; i < PIN_DIGITS; i++) {
            this.dots.push(dots.appendChild(h('div', 'by-pin-dot')) as HTMLElement);
        }
        var keys = this.el.appendChild(h('div', 'by-pin-keys')) as HTMLElement;
        this.pills.clear();
        for (i = 1; i <= 9; i++) {
            this.key(keys, h('div', 'by-pin-key', String(i)), i);
        }
        var out = h('div', 'by-pin-key');
        out.appendChild(icon('back', 'by-pin-sign'));
        this.pills.add(keys.appendChild(out) as HTMLElement, function () { self.leave(); });
        this.key(keys, h('div', 'by-pin-key', '0'), 0);
        var erase = h('div', 'by-pin-key');
        erase.appendChild(icon('backspace', 'by-pin-sign'));
        this.pills.add(keys.appendChild(erase) as HTMLElement, function () { self.draw(self.pin.slice(0, -1), ask.subtitle); });
        this.pills.focus(4);
        this.pills.setFocused(true);
        this.named(ask.subtitle, ask.picture);
        setShown(this.el, true);
    }

    /** The profile's name and picture, also where they come after the pad opened (at the app's start) */
    named(name: string, picture: string): void {
        if (this.ask && !this.pin) {
            this.ask.subtitle = name;
            this.draw('', name);
        }
        if (picture) {
            setSrc(this.picture as HTMLImageElement, picture);
        }
        (this.picture as HTMLElement).style.display = picture ? '' : 'none';
    }

    close(): void {
        this.ask = null;
        this.pin = '';
        setShown(this.el, false);
        this.el.innerHTML = '';
    }

    /** Takes every key while shown */
    onKey(code: number): boolean {
        if (!this.ask) {
            return false;
        }
        var number = digit(code);
        if (number >= 0) {
            this.enter(number);
            return true;
        }
        var at = this.pills.at;
        switch (code) {
            case KEY.LEFT:
            case KEY.RIGHT:
                var to = at + (code === KEY.LEFT ? -1 : 1);
                if (to >= 0 && Math.floor(to / COLUMNS) === Math.floor(at / COLUMNS)) {
                    this.pills.focus(to);
                }
                break;
            case KEY.UP:
            case KEY.DOWN:
                var row = at + (code === KEY.UP ? -COLUMNS : COLUMNS);
                if (row >= 0 && row < this.pills.count) {
                    this.pills.focus(row);
                }
                break;
            case KEY.OK:
            case KEY.HOLD:
                this.pills.press();
                break;
            case KEY.BACK:
                this.leave();
                break;
        }
        return true;
    }

    private key(keys: HTMLElement, el: HTMLElement, number: number): void {
        var self = this;
        this.pills.add(keys.appendChild(el) as HTMLElement, function () { self.enter(number); });
    }

    private enter(number: number): void {
        var ask = this.ask as PinAsk;
        this.draw(this.pin + number, ask.subtitle);
        if (this.pin.length === PIN_DIGITS) {
            var wrong = ask.entered(this.pin);
            if (wrong) {
                this.draw('', wrong, true);
            }
        }
    }

    private leave(): void {
        var back = (this.ask as PinAsk).back;
        this.close();
        back();
    }

    private draw(pin: string, line: string, wrong?: boolean): void {
        this.pin = pin;
        this.dots.forEach(function (d, i) { toggleClass(d, 'by-pin-dot--on', i < pin.length); });
        setText(this.line as HTMLElement, line);
        toggleClass(this.line as HTMLElement, 'by-pin-wrong', !!wrong);
    }
}
