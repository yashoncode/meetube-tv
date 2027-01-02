// What shows small over a playing video while its controls are away (Settings › Screens › Signs on the video): a thin
// line along the bottom of the screen as far as the video has played, the sign of a paused video and the speed it plays
// at where that is not normal. Drawn only as one of them changes.

import { h, setText } from '../core/dom.js';
import { prefs } from '../api/prefs.js';
import { icon } from '../ui/icons.js';

/** (out of the row, not only unseen: the speed takes the pause sign's place) */
function show(el: HTMLElement, on: boolean): void {
    el.style.display = on ? '' : 'none';
}

export class Signs {
    private line: HTMLElement;
    private fill: HTMLElement;
    private box: HTMLElement;
    private pause: HTMLElement;
    private speed: HTMLElement;
    private drawn = '';

    constructor(root: HTMLElement) {
        this.line = root.appendChild(h('div', 'by-signs-line')) as HTMLElement;
        this.fill = this.line.appendChild(h('div', 'by-signs-fill')) as HTMLElement;
        this.box = root.appendChild(h('div', 'by-signs')) as HTMLElement;
        this.pause = this.box.appendChild(icon('pause', 'by-sign by-sign-pause')) as HTMLElement;
        this.speed = this.box.appendChild(h('div', 'by-sign')) as HTMLElement;
        [this.line, this.pause, this.speed].forEach(function (el) { show(el, false); });
    }

    /** share: how far it has played (0..1), paused, its speed's name ('' normal); clear: nothing else over the picture
     * (false: none of the signs shows) */
    draw(clear: boolean, share: number, paused: boolean, speed: string): void {
        var on = clear ? prefs().playerSigns : [];
        var line = on.indexOf('progress') >= 0;
        var pause = paused && on.indexOf('pause') >= 0;
        var rate = on.indexOf('speed') >= 0 ? speed : '';
        // (a thousandth of the width: a pixel and a bit)
        var at = line ? Math.max(0, Math.min(1, share)).toFixed(3) : '';
        var now = at + ' ' + pause + ' ' + rate;
        if (now === this.drawn) {
            return;
        }
        this.drawn = now;
        show(this.line, line);
        if (line) {
            this.fill.style.webkitTransform = 'scaleX(' + at + ')';
        }
        show(this.pause, pause);
        setText(this.speed, rate);
        show(this.speed, !!rate);
    }
}
