// A profile's PIN (the logo's list, Settings › Account & phone): four digits asked before the profile opens, so that
// others at home stay out of it. Kept per profile, by its key; a profile opened stays open until the app was out of
// sight for a while (AWAY_MS), or starts anew. Forgotten: signing in to its Google account again takes it off.
// ponytail: a family lock. Four digits kept on the TV cannot withstand someone with access to its storage; the hash
// only keeps them from being read there.

import { load, save } from '../core/store.js';
import { hash } from './kept-rows.js';

var KEY = 'youtube.pins';
/** The profiles opened in this run of the app; through its own restart (main.ts restartApp) in the page's session */
var OPEN_KEY = 'meetube.pinsOpen';
/** How long the app may be out of sight before a PIN is asked again */
export var AWAY_MS = 10 * 60000;
export var PIN_DIGITS = 4;

var pins: { [profile: string]: string } = load<{ [profile: string]: string }>(KEY) || {};
var opened = openedBefore();
/** Kids mode's PIN is kept as a profile's, under this name: set, Kids mode is on (api/kids.ts). Turning it on or off restarts
 * the app, so within a run it stays as it was at the start */
export var KIDS = 'kids';
export var kidsOn = hasPin(KIDS);
var hiddenAt = 0;

function openedBefore(): string[] {
    try {
        return (window.sessionStorage.getItem(OPEN_KEY) || '').split('\n');
    } catch (e) {
        return [];
    }
}

function setOpened(list: string[]): void {
    opened = list;
    try {
        window.sessionStorage.setItem(OPEN_KEY, list.join('\n'));
    } catch (e) {
        // (storage unavailable: asked again after the app's own restart)
    }
}

export function hasPin(profile: string): boolean {
    return Object.prototype.hasOwnProperty.call(pins, profile);
}

export function pinRight(profile: string, pin: string): boolean {
    return hasPin(profile) && pins[profile] === hash(profile + pin);
}

/** Sets profile's PIN ('' takes it off); false when the storage did not take it (then nothing changed) */
export function setPin(profile: string, pin: string): boolean {
    var next: { [profile: string]: string } = {};
    for (var p in pins) {
        if (p !== profile) {
            next[p] = pins[p];
        }
    }
    if (pin) {
        next[profile] = hash(profile + pin);
    }
    if (!save(KEY, next)) {
        return false;
    }
    pins = next;
    openPin(profile);
    return true;
}

/** A Google account signed in again: the PINs of it and its channels go (a profile's key ends in its Google account's) */
export function dropPins(google: string): void {
    Object.keys(pins).forEach(function (p) {
        if (p.split('||')[1] === google) {
            setPin(p, '');
        }
    });
}

/** Whether profile has a PIN that was not entered yet, or too long ago */
export function pinLocks(profile: string): boolean {
    if (hiddenAt && Date.now() - hiddenAt > AWAY_MS) {
        setOpened([]);
        hiddenAt = 0;
    }
    return hasPin(profile) && opened.indexOf(profile) < 0;
}

/** profile's PIN was entered */
export function openPin(profile: string): void {
    setOpened(opened.concat([profile]));
}

/** profile is the one in use now: any other asks for its PIN again */
export function onlyOpen(profile: string): void {
    setOpened(opened.filter(function (p) { return p === profile; }));
}

/** The app went out of sight, or is back */
export function pinsAway(hidden: boolean, profile: string): void {
    if (hidden) {
        hiddenAt = Date.now();
    } else {
        pinLocks(profile);
        hiddenAt = 0;
    }
}
