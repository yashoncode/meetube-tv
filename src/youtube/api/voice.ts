// Yandex's voice-over translation (Settings › Add-ons › Yandex voice-over), in the Android app alone: the shell asks
// Yandex for it, sends the video's sound where Yandex asks for it, and plays the translated speech over the video on
// its clock (android/.../Voice.java, Vot.java). This side says which video (its smallest sound's address as a guest:
// streams.ts smallestSound), hears how it goes (window.meetubeVoice) and the subtitles that come with it
// (window.meetubeVoiceCues), and keeps the Yandex account for the lively voices (YandexAccount.java: the shell keeps
// its token; the page knows its login alone).
import { tr } from '../core/i18n.js';
import { android } from '../core/platform.js';
import { pageToken } from '../core/store.js';
import { prefs } from './prefs.js';
import { base, smallestSound, streams, Streams } from './streams.js';

/** How a voice-over goes, as the shell tells it: 'asking', 'waiting' (remaining s), 'sending' (done of all pieces of
 * the video's sound), 'on' (the speech plays), 'silent' (it has nothing more to say: past the end
 * of a first part, the rest still made) and 'speaking' (it has again), 'same' (started by Automatically, the video is already spoken in the
 * language translated to: language, as YouTube or Yandex heard it; nothing to translate), 'error' (why: 'sound',
 * 'network', 'service', 'account', 'time', 'speech'; text: the service's own words) */
export interface VoiceState {
    id: string;
    state: string;
    language?: string;
    lively?: boolean;
    remaining?: number;
    done?: number;
    all?: number;
    why?: string;
    text?: string;
}

/** A subtitle line from Yandex: its start and end (ms) and text */
export type VoiceCue = [number, number, string];

var heard: ((state: VoiceState) => void) | null = null;
var cuesHeard: ((id: string, cues: VoiceCue[]) => void) | null = null;
var asked = '';
/** The player's own volume (0-1, 0 muted), which the speech follows (voiceVolume) */
var share = 1;

/** Whether this app has the voice-over (an Android shell that has it) */
export function hasVoice(): boolean {
    var shell = android();
    return !!(shell && shell.voice && shell.yandexAccount);
}

/** Whether the voice-over is offered: the app has it and Settings has it on */
export function voiceOffered(): boolean {
    return hasVoice() && prefs().voiceOn;
}

/** Who hears how the voice-over goes, and its subtitles (the player: one at a time) */
export function hearVoice(state: (state: VoiceState) => void, cues: (id: string, cues: VoiceCue[]) => void): void {
    heard = state;
    cuesHeard = cues;
    var w = window as unknown as { meetubeVoice?: (s: VoiceState) => void; meetubeVoiceCues?: (id: string, c: VoiceCue[]) => void };
    w.meetubeVoice = function (s) {
        if (s && s.id === asked && heard) {
            heard(s);
        }
    };
    w.meetubeVoiceCues = function (id, c) {
        if (id === asked && cuesHeard && c instanceof Array) {
            cuesHeard(id, c);
        }
    };
}

/** The voice-over of video id asked for (its title and length, s): its sound's address looked up first, as a guest.
 * auto: Settings' Automatically started it, so a video YouTube says is spoken in the language translated to is left as
 * it is ('same', nothing asked of Yandex); the shell too stops there if Yandex hears that language (from the button:
 * asked whatever the language) */
export function startVoice(id: string, title: string, duration: number, auto: boolean): void {
    var shell = android();
    if (!shell || !shell.voice) {
        return;
    }
    asked = id;
    var p = prefs();
    var lively = p.voiceLively && yandexLogin() !== null;
    var tell = function (s: VoiceState): void {
        if (asked === id && heard) {
            heard(s);
        }
    };
    var ask = function (audio: { url: string; length: number } | null): void {
        if (asked !== id) {
            return;
        }
        shell!.voice!(JSON.stringify({ id: id, title: title, duration: duration, from: 'auto', to: p.voiceTo, lively: lively,
            volume: p.voiceVolume / 100 * share, chime: p.voiceChime, audio: audio, auto: auto }), pageToken());
    };
    // (by itself: the chip says nothing until the video's language is known not to be the one translated to)
    if (!auto) {
        tell({ id: id, state: 'asking', lively: lively });
    }
    streams(id).then(function (s) {
        var spoken = auto ? spokenLanguage(s) : '';
        if (spoken && base(spoken).toLowerCase() === base(p.voiceTo)) {
            tell({ id: id, state: 'same', language: spoken });
            return;
        }
        if (auto) {
            tell({ id: id, state: 'asking', lively: lively });
        }
        var f = smallestSound(s);
        ask(f ? { url: f.url, length: f.length } : null);
    }, function () {
        if (auto) {
            tell({ id: id, state: 'asking', lively: lively });
        }
        ask(null);
    });
}

/** The language the video is spoken in as YouTube knows it ('' not known): its original audio track's ("en.4", where
 * it has dubs), else that of the speech recognition subtitles of its default audio */
function spokenLanguage(s: Streams): string {
    var original = s.audios.filter(function (t) { return t.original && !!t.id; })[0];
    if (original) {
        return original.id.split('.')[0];
    }
    if (s.translations && s.translations.heard) {
        return s.translations.heard;
    }
    var asr = s.captions.filter(function (c) { return c.kind === 'asr' && !!c.language; })[0];
    return asr ? asr.language : '';
}

/** No voice-over any more */
export function stopVoice(): void {
    var shell = android();
    if (asked && shell && shell.voiceStop) {
        shell.voiceStop(pageToken());
    }
    asked = '';
}

/** The video whose voice-over is asked for ('' none) */
export function voiceAsked(): string {
    return asked;
}

/** The speech's volume: as Settings has it now, at the player's own (level 0-1, 0 muted; not given: as last told) */
export function voiceVolume(level?: number): void {
    if (level !== undefined) {
        share = level;
    }
    var shell = android();
    if (asked && shell && shell.voiceVolume) {
        shell.voiceVolume(prefs().voiceVolume / 100 * share, pageToken());
    }
}

/** The video's clock (s), for the shell to keep the speech on it where the web view's player plays */
export function voiceTime(t: number, paused: boolean, rate: number): void {
    var shell = android();
    if (asked && shell && shell.voiceTime) {
        shell.voiceTime(t, paused, rate, pageToken());
    }
}

/** What the state says to the viewer */
export function voiceSays(s: VoiceState): string {
    switch (s.state) {
        case 'asking':
            return tr('Yandex voice-over: asking for it');
        case 'waiting':
            return s.remaining && s.remaining > 0 ? tr('Yandex voice-over: ready in about {1} s', String(s.remaining)) : tr('Yandex voice-over: translating');
        case 'sending':
            return tr('Yandex voice-over: sending the video\'s sound ({1} of {2})', String((s.done || 0) + 1), String(s.all || 1));
        case 'on':
            return s.lively ? tr('Yandex voice-over: on, lively voice') : tr('Yandex voice-over: on');
        case 'error':
            return voiceFailure(s);
    }
    return '';
}

function voiceFailure(s: VoiceState): string {
    switch (s.why) {
        case 'sound':
            return tr('Yandex voice-over: the video\'s sound could not be read for Yandex');
        case 'network':
            return tr('Yandex voice-over: Yandex could not be reached');
        case 'account':
            return tr('Yandex voice-over: sign in to Yandex again (Settings › Add-ons)');
        case 'time':
            return tr('Yandex voice-over: Yandex took too long, try again later');
        case 'speech':
            return tr('Yandex voice-over: the translation did not play');
    }
    return s.text ? tr('Yandex voice-over: {1}', s.text) : tr('Yandex voice-over: Yandex could not translate this video');
}

/** The Yandex account's login ('' signed in with none told; null: not signed in) */
export function yandexLogin(): string | null {
    var shell = android();
    if (!shell || !shell.yandexAccount) {
        return null;
    }
    try {
        var o = JSON.parse(shell.yandexAccount(pageToken()) || '{}') as { login?: string };
        return typeof o.login === 'string' ? o.login : null;
    } catch (e) {
        return null;
    }
}

/** A new Yandex sign-in, on Yandex's own pages over the app (the shell takes the code from them by itself): done hears
 * the login, or the failure ('cancelled' Back there, 'denied' access refused, 'code', 'network', 'refused') */
export function yandexSignIn(done: (login: string | null, error: string) => void): void {
    var shell = android();
    if (!shell || !shell.yandexSignIn) {
        done(null, 'refused');
        return;
    }
    (window as unknown as { meetubeYandex?: (o: { login?: string; error?: string }) => void }).meetubeYandex = function (o) {
        done(o && typeof o.login === 'string' ? o.login : null, o && o.error || '');
    };
    shell.yandexSignIn(pageToken());
}

export function yandexSignOut(): void {
    var shell = android();
    if (shell && shell.yandexSignOut) {
        shell.yandexSignOut(pageToken());
    }
}
