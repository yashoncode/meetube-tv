// The screensaver (Settings › Screen off and dimming › Screensaver): after the set minutes without a button press while
// no picture runs, the whole screen becomes a phone's lock screen: a big glassy time with the day over it, and Home's
// recommended videos passing behind it one after the other, each as a card (its picture, name and channel) over a soft
// blur of the same picture. OK pressed twice plays the video on the card; OK once, Back or any other button only closes it,
// and does nothing else (main.ts gives it every key while it shows). The wait is ui/dim.ts's: it asks here at each check,
// and dims nothing while this shows. Only transforms and opacity move (each card one CSS animation), the blur is the
// card's picture drawn once onto a tiny canvas, and all of it is thrown away as it closes. The time moves a few pixels at
// each card, kind to an OLED; after KEEP_MS the TV's own screensaver may come (main.ts initScreenSaver), so a TV
// left alone still goes to sleep. Styled by app.css (by-saver), the same in every theme.

import { firstPicture, h, setPicture, setText, translate } from '../core/dom.js';
import { tr } from '../core/i18n.js';
import { KEY } from '../core/keys.js';
import { takesPointer } from '../core/pointer.js';
import { hourText, pad2, twelveHour } from '../core/time.js';
import { dearrowTitle } from '../api/dearrow.js';
import { largestThumbnail, Video } from '../api/feed.js';
import { prefs } from '../api/prefs.js';
import { dayText } from './clock.js';

/** What the app gives it (main.ts) */
export interface SaverHost {
    /** It may not come now (a profile's PIN is asked, the app is hidden) */
    blocked: () => boolean;
    /** It is about to show (the tile's preview stops) */
    shows: () => void;
    /** The videos to show, asked anew each time it comes */
    videos: () => Promise<Video[]>;
    play: (video: Video) => void;
}

/** A card's stay: its CSS animation (by-saver-pass) is LEAVE_MS longer, so it leaves as the next one comes */
var CARD_MS = 9000;
var LEAVE_MS = 1000;
/** A picture not come when its card is due: looked at again this soon, with the next video's */
var RETRY_MS = 2500;
/** A second OK within this plays the video; else the first one closes */
var TWICE_MS = 450;
/** The TV's own screensaver is kept away this long at most */
var KEEP_MS = 60 * 60 * 1000;
/** The time's places, in turn (pixels from its own) */
var PLACES = [[0, 0], [10, 6], [-8, 10], [6, -6], [-12, 0], [0, 12]];

interface Card {
    video: Video;
    src: string;
    img: HTMLImageElement;
}

var host: SaverHost;
var root: HTMLElement | null = null;
var clock: HTMLElement;
var time: HTMLElement;
var day: HTMLElement;
var stage: HTMLElement;
var since = 0;
var videos: Video[] = [];
/** The next video asked for, the card ready to come, the one showing and how many have come */
var at = 0;
var ready: Card | null = null;
var showing: Video | null = null;
var count = 0;
var clockTimer = 0;
var cardTimer = 0;
/** The first OK's wait for a second, and the video it was pressed on */
var okTimer = 0;
var okOn: Video | null = null;

export function initSaver(by: SaverHost): void {
    host = by;
    document.addEventListener('visibilitychange', saverClose);
}

export function saverShown(): boolean {
    return !!root;
}

/** The TV's own screensaver stays away for now */
export function saverKeepsOn(): boolean {
    return !!root && Date.now() - since < KEEP_MS;
}

/** What it covers the screen with (null: not shown; the pointer's layer: a click is OK) */
export function saverLayer(): HTMLElement | null {
    return root;
}

/** ui/dim.ts's check: nothing pressed for idle ms, running: a picture runs. Comes, or goes for a picture started
 * without a button (a phone's); whether it shows */
export function saverIdle(idle: number, running: boolean): boolean {
    var minutes = prefs().saverAfter;
    if (root && running) {
        saverClose();
    } else if (!root && minutes && !running && idle >= minutes * 60000) {
        saverShow();
    }
    return !!root;
}

/** A key while it shows: OK twice plays the video showing, anything else closes it (false: not shown, the key is the
 * app's) */
export function saverKey(code: number): boolean {
    if (!root) {
        return false;
    }
    if (code !== KEY.OK) {
        saverClose();
    } else if (okTimer) {
        var video = okOn;
        saverClose();
        if (video) {
            host.play(video);
        }
    } else {
        okOn = showing;
        okTimer = setTimeout(saverClose, TWICE_MS) as unknown as number;
    }
    return true;
}

/** Shows it now (its wait is over; Settings: a choice made) */
export function saverShow(): void {
    if (root || host.blocked()) {
        return;
    }
    host.shows();
    var el = root = h('div', 'by-saver');
    stage = el.appendChild(h('div', 'by-saver-stage')) as HTMLElement;
    clock = el.appendChild(h('div', 'by-saver-clock')) as HTMLElement;
    day = clock.appendChild(h('div', 'by-saver-day')) as HTMLElement;
    time = clock.appendChild(h('div', 'by-saver-time')) as HTMLElement;
    takesPointer(el, function () { return {}; });
    since = Date.now();
    tick();
    clockTimer = setInterval(tick, 1000) as unknown as number;
    document.body.appendChild(el);
    host.videos().then(function (got) {
        // (closed meanwhile, or closed and come again: that one asked for its own)
        if (root === el && got.length) {
            videos = got;
            load();
            cardTimer = setTimeout(turn, 400) as unknown as number;
        }
    }, function () { /* no videos: the time alone */ });
}

export function saverClose(): void {
    if (!root) {
        return;
    }
    clearInterval(clockTimer);
    clearTimeout(cardTimer);
    clearTimeout(okTimer);
    document.body.removeChild(root);
    root = ready = showing = okOn = null;
    okTimer = at = count = 0;
    videos = [];
}

function tick(): void {
    var now = new Date();
    setText(time, hourText(now.getHours(), twelveHour()) + ':' + pad2(now.getMinutes()));
    setText(day, dayText());
}

/** The next video's picture, its card ready once it came */
function load(): void {
    var video = videos[at++ % videos.length];
    var el = root;
    ready = null;
    firstPicture([largestThumbnail(video.id), 'https://i.ytimg.com/vi/' + video.id + '/hqdefault.jpg'], function (img, src) {
        // (late: another video's turn, or closed)
        if (root === el && videos[(at - 1) % videos.length] === video) {
            ready = { video: video, src: src, img: img };
        }
    });
}

/** The next card comes, if its picture did */
function turn(): void {
    var card = ready;
    if (card) {
        show(card);
    }
    load();
    cardTimer = setTimeout(turn, card ? CARD_MS : RETRY_MS) as unknown as number;
}

function show(card: Card): void {
    var video = card.video;
    var el = h('div', 'by-saver-pass');
    var blur = el.appendChild(h('canvas', 'by-saver-blur')) as HTMLCanvasElement;
    blur.width = 32;
    blur.height = 18;
    // (an hqdefault's 16:9 picture is the middle of a 4:3 one)
    var high = card.img.naturalWidth * 9 / 16;
    (blur.getContext('2d') as CanvasRenderingContext2D).drawImage(card.img, 0, (card.img.naturalHeight - high) / 2, card.img.naturalWidth, high, 0, 0, 32, 18);
    el.appendChild(h('div', 'by-saver-shade'));
    var box = el.appendChild(h('div', 'by-saver-card'));
    var img = box.appendChild(h('img', 'by-saver-img')) as HTMLImageElement;
    setPicture(img, card.src);
    box.appendChild(h('div', 'by-saver-title', dearrowTitle(video.id, video.title)));
    box.appendChild(h('div', 'by-saver-channel', video.channel));
    // (with the card, not left standing: kind to an OLED)
    box.appendChild(h('div', 'by-saver-hint', tr('Press OK twice to play, Back to close')));
    stage.appendChild(el);
    showing = video;
    var place = PLACES[count++ % PLACES.length];
    translate(clock, place[0], place[1]);
    setTimeout(function () {
        if (el.parentNode) {
            el.parentNode.removeChild(el);
        }
    }, CARD_MS + LEAVE_MS);
}
