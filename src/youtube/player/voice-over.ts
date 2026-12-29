// The player's side of Yandex's voice-over translation (api/voice.ts): the watch page's button and the shortcut turn
// it on and off for the video playing, Settings' Automatically turns it on with every video not already spoken in the
// language translated to (as YouTube knows the video's language, else as Yandex hears it); a chip over the picture
// says how it goes while it is asked for (the service may take minutes for a video it has not translated before), the
// video's own sound is lowered while the speech plays (Settings: Original volume), and Yandex's subtitles come as one
// more choice of the Subtitles panel. The player tells it of every start and close and of the video's clock.
import { tr } from '../core/i18n.js';
import { prefs } from '../api/prefs.js';
import { hearVoice, startVoice, stopVoice, voiceOffered, voiceSays, VoiceState, voiceTime } from '../api/voice.js';
import { PROBLEM, toast } from '../ui/toast.js';
import { Cue } from './subtitles.js';

/** What the voice-over asks of the player */
export interface VoiceHooks {
    /** The video's own sound at this share of the player's volume (1: as it is) */
    duck(share: number): void;
    /** Yandex's subtitles for the video (none: gone) */
    cues(cues: Cue[] | null): void;
    /** It went on or off: the button drawn anew */
    drawn(): void;
    /** The notice's words ('' none): over the picture, and under the title while the controls show */
    says(text: string): void;
}

/** How long the chip says the voice-over is on (ms) */
var ON_SAID_MS = 4000;
/** The video's clock is told the shell at most this often while it plays on (ms): every change at once */
var TIME_MS = 1000;

export class VoiceOver {
    /** The video it is on for ('' off) */
    private id = '';
    /** A video the viewer turned it off for: Automatically leaves it off there */
    private refused = '';
    private chipTimer = 0;
    private toldAt = 0;

    constructor(private hooks: VoiceHooks) {
        var self = this;
        hearVoice(function (s) { self.heard(s); }, function (id, cues) {
            if (id === self.id) {
                self.hooks.cues(cues.map(function (c) { return { start: c[0] / 1000, end: c[1] / 1000, text: c[2] }; }));
            }
        });
    }

    /** Whether it can be had for what plays (not a live stream; Settings has it) */
    offered(live: boolean): boolean {
        return voiceOffered() && !live;
    }

    /** Whether it is on (asked for, or playing) */
    on(): boolean {
        return !!this.id;
    }

    /** The button or the shortcut: on for the video, or off */
    flip(id: string, title: string, duration: number, live: boolean): void {
        if (this.id) {
            this.refused = this.id;
            this.stop();
            toast(tr('Yandex voice-over off'), 'translate');
            return;
        }
        if (!this.offered(live)) {
            toast(live ? tr('Yandex voice-over is not made for live streams') : tr('Turn on Yandex voice-over in Settings › Add-ons'), 'translate');
            return;
        }
        this.refused = '';
        this.begin(id, title, duration, false);
    }

    /** A video started playing (its picture moves): one before it stops, Automatically starts it */
    started(id: string, title: string, duration: number, live: boolean): void {
        if (this.id && this.id !== id) {
            this.stop();
        }
        if (!this.id && prefs().voiceAuto && this.offered(live) && this.refused !== id) {
            this.begin(id, title, duration, true);
        }
    }

    /** Another video is to start: the speech of this one stops now, not as the next one moves */
    leaving(id: string): void {
        if (this.id && this.id !== id) {
            this.stop();
        }
    }

    /** Off: the speech stops, the video's sound as it was, the subtitles gone */
    stop(): void {
        if (!this.id) {
            return;
        }
        this.id = '';
        stopVoice();
        this.hooks.duck(1);
        this.hooks.cues(null);
        this.say('');
        this.hooks.drawn();
    }

    /** The video's clock (s): told at every change (force), else once a second */
    time(t: number, paused: boolean, rate: number, force: boolean): void {
        var now = Date.now();
        if (this.id && (force || now - this.toldAt >= TIME_MS)) {
            this.toldAt = now;
            voiceTime(t, paused, rate);
        }
    }

    /** On for the video; auto: by Settings' Automatically (a video already in the language translated to is left be) */
    private begin(id: string, title: string, duration: number, auto: boolean): void {
        this.id = id;
        this.toldAt = 0;
        startVoice(id, title, duration, auto);
        this.hooks.drawn();
    }

    private heard(s: VoiceState): void {
        if (s.id !== this.id) {
            return;
        }
        // (Automatically, a video already spoken in that language: off without a word, and left off for it; the
        // button still turns it on)
        if (s.state === 'same') {
            this.refused = this.id;
            this.stop();
            return;
        }
        if (s.state === 'error') {
            this.say('');
            toast(voiceSays(s), 'translate', PROBLEM);
            this.refused = this.id;
            this.stop();
            return;
        }
        // (the video's own sound at full while the speech has nothing to say)
        if (s.state === 'silent' || s.state === 'speaking') {
            this.hooks.duck(s.state === 'silent' ? 1 : prefs().voiceDuck / 100);
            return;
        }
        if (s.state === 'on') {
            this.hooks.duck(prefs().voiceDuck / 100);
            this.say(voiceSays(s), ON_SAID_MS);
            return;
        }
        this.say(voiceSays(s));
    }

    /** The chip's words ('' none), for ms (0: until the next) */
    private say(text: string, ms?: number): void {
        var self = this;
        clearTimeout(this.chipTimer);
        this.hooks.says(text);
        if (text && ms) {
            this.chipTimer = setTimeout(function () { self.hooks.says(''); }, ms) as unknown as number;
        }
    }
}
