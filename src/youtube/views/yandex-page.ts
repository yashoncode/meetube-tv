// Settings › Add-ons › Yandex voice-over › Yandex account: the sign-in for Yandex's lively voices. OK opens Yandex's own
// sign-in pages over the app (the shell's YandexSignIn.java), moved about there with the remote: signed in by Yandex's
// QR code with the phone's camera (or the Yandex ID app), or by login. Once access is allowed there, the shell takes Yandex's code by
// itself and asks Yandex for the token (YandexAccount.java): nothing is typed. Signed in, the page says as whom, and OK
// signs out. Back closes it. Its look: the text page's (by-langs).
import { h, setShown, setText } from '../core/dom.js';
import { tr } from '../core/i18n.js';
import { KEY } from '../core/keys.js';
import { yandexLogin, yandexSignIn, yandexSignOut } from '../api/voice.js';
import { Keyboard, KeyboardLabels } from '../ui/keyboard.js';
import { toast } from '../ui/toast.js';
import { sideKey } from '../ui/youtube-keyboard.js';

export class YandexPage {
    el: HTMLElement;
    shown = false;
    private title: HTMLElement;
    private steps: HTMLElement;
    private said: HTMLElement;
    private keyboard: Keyboard;
    private labels: KeyboardLabels;
    /** Yandex's sign-in is open over the app, or its code is with Yandex: keys wait for the answer */
    private checking = false;
    /** The keys that sign in and out, named in the app's language */
    private into = tr('Sign in');
    private out = tr('Sign out');
    /** Told when the account changed (signed in or out) */
    changed: () => void = function () { return undefined; };

    constructor(parent: HTMLElement) {
        var self = this;
        this.el = h('div', 'by-langs by-yandex');
        this.title = this.el.appendChild(h('div', 'by-langs-title')) as HTMLElement;
        this.steps = this.el.appendChild(h('div', 'by-yandex-steps')) as HTMLElement;
        this.said = this.el.appendChild(h('div', 'by-yandex-said')) as HTMLElement;
        // (none of the special keys: the page's one key is its own)
        this.labels = { space: ' ', del: '', clear: '' };
        this.keyboard = new Keyboard(this.labels, function () { return undefined; }, [[this.into]]);
        this.keyboard.actions[this.into] = function () { self.signIn(); };
        this.keyboard.actions[this.out] = function () { self.signOut(); };
        this.dress();
        var keys = this.el.appendChild(h('div', 'by-langs-keys by-yandex-keys')) as HTMLElement;
        keys.appendChild(this.keyboard.el);
        setShown(this.el, false);
        parent.appendChild(this.el);
    }

    open(): void {
        this.shown = true;
        this.checking = false;
        this.show();
        setShown(this.el, true);
        this.keyboard.setFocused(true);
    }

    close(): void {
        if (this.shown) {
            this.shown = false;
            setShown(this.el, false);
        }
    }

    layer(): HTMLElement | null {
        return this.shown ? this.el : null;
    }

    onKey(code: number): boolean {
        if (code === KEY.BACK) {
            this.close();
            return true;
        }
        if (!this.checking) {
            this.keyboard.onKey(code);
        }
        return true;
    }

    /** As the account is now: signed in (who, and OK signs out), or how the sign-in goes (OK opens it) */
    private show(): void {
        var login = yandexLogin();
        if (login !== null) {
            setText(this.title, tr('Yandex account'));
            setText(this.steps, login ? tr('Signed in to Yandex as {1}. Lively voices are used where Yandex has them for the video\'s language.', login)
                : tr('Signed in to Yandex. Lively voices are used where Yandex has them for the video\'s language.'));
            setText(this.said, '');
            this.keyboard.setLayout(this.labels, [[this.out]], this.out);
            this.dress();
            return;
        }
        setText(this.title, tr('Sign in to Yandex'));
        var steps = this.steps;
        steps.innerHTML = '';
        [tr('1. Press Sign in: Yandex\'s sign-in page opens here on the TV.'),
            tr('2. Sign in there: by Yandex\'s QR code with your phone\'s camera, or by your login.'),
            tr('3. Allow access: the TV finishes the sign-in by itself.')].forEach(function (line, i) {
            steps.appendChild(h('div', i ? 'by-yandex-step' : 'by-yandex-step by-yandex-step--first', line));
        });
        setText(this.said, tr('Lively voices need a Yandex account; the standard voice works without one.'));
        this.keyboard.setLayout(this.labels, [[this.into]], this.into);
        this.dress();
    }

    private dress(): void {
        sideKey(this.keyboard, this.into);
        sideKey(this.keyboard, this.out);
    }

    /** Yandex's sign-in over the app; the shell hands its code to Yandex and says how it went */
    private signIn(): void {
        var self = this;
        this.checking = true;
        setText(this.said, tr('Signing in to Yandex…'));
        yandexSignIn(function (login, error) {
            self.checking = false;
            if (!self.shown) {
                return;
            }
            if (login !== null) {
                toast(login ? tr('Signed in to Yandex as {1}', login) : tr('Signed in to Yandex'), 'check');
                // (closed first: Settings under it is drawn anew only once no page is over it)
                self.close();
                self.changed();
                return;
            }
            self.show();
            setText(self.said, error === 'cancelled' ? tr('Lively voices need a Yandex account; the standard voice works without one.')
                : error === 'denied' ? tr('Access was not allowed on Yandex\'s page. Try again.')
                : error === 'network' ? tr('Yandex could not be reached. Try again.') : tr('Yandex refused the sign-in. Try again.'));
        });
    }

    private signOut(): void {
        yandexSignOut();
        toast(tr('Signed out of Yandex'), 'check');
        this.changed();
        this.show();
    }
}
