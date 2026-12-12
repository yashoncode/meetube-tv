// MeeTube TV 2 installs over MeeTube TV 1.x (the same app), whose signed-in accounts stay in the app's files:
// global_prefs/media_service_account_data, accounts split by %AR% and each one's fields by %OB% (id, name, picture,
// selected, refresh token, email, ...). Those refresh tokens come from the same TV client this app signs in with, so
// the account carries over without a new code: each is exchanged for an access token and stored as a sign-in made
// here (api/signin.ts keepAccount). Done once: a token Google no longer accepts is skipped, never asked again.

import { android } from '../core/platform.js';
import { problemOf } from '../core/problems.js';
import { load, save } from '../core/store.js';
import { keepAccount } from './signin.js';
import { Identity, oauth } from './youtube.js';

export interface OldAccount {
    name: string;
    token: string;
    selected: boolean;
}

var DONE_KEY = 'youtube.oldAccounts';

/** The accounts in 1.x's file with a token, the selected one last (the one that is used after) */
export function oldAccountsOf(text: string): OldAccount[] {
    var list: OldAccount[] = [];
    var specs = (text || '').split('%AR%');
    for (var i = 0; i < specs.length; i++) {
        var fields = specs[i].split('%OB%');
        var token = fields[4];
        if (token && token !== 'null' && token.replace(/\s/g, '')) {
            list.push({ name: fields[1] && fields[1] !== 'null' ? fields[1] : '', token: token, selected: fields[3] === 'true' });
        }
    }
    return list.filter(function (a) { return !a.selected; }).concat(list.filter(function (a) { return a.selected; }));
}

/** One old account taken (null: Google no longer accepts its sign-in); rejects when no answer came (try again later) */
function take(account: OldAccount): Promise<Identity | null> {
    return oauth('/o/oauth2/token', { refresh_token: account.token, grant_type: 'refresh_token' }, true, 0).then(function (r) {
        if (r.status === 200 && r.reply && r.reply.access_token) {
            return keepAccount({ access: r.reply.access_token, refresh: account.token, life: (+r.reply.expires_in || 3600) * 1000 });
        }
        if (r.status === 400 || r.status === 401) {
            problemOf('warn', 'signin', 'an account from the old app is no longer signed in', { status: r.status, body: r.text });
            return null;
        }
        throw { status: r.status, body: r.text, message: 'Google gave no answer (' + r.status + ')' };
    });
}

/** Whether there are accounts from the old app still to take */
export function oldSignInWaits(): boolean {
    var shell = android();
    return !!shell && !!shell.oldAccounts && !load<boolean>(DONE_KEY);
}

/** Takes the old app's accounts, once (resolves to the one to use: null if none came over). A failed attempt (no
 * network) is made again at the next start. */
export function takeOldSignIn(): Promise<Identity | null> {
    var shell = android();
    if (!oldSignInWaits() || !shell || !shell.oldAccounts) {
        return Promise.resolve(null);
    }
    var list = oldAccountsOf(shell.oldAccounts());
    var used: Identity | null = null;
    var chain: Promise<void> = Promise.resolve();
    list.forEach(function (account) {
        chain = chain.then(function () {
            return take(account).then(function (identity) {
                if (identity) {
                    used = identity;
                }
            });
        });
    });
    return chain.then(function () {
        save(DONE_KEY, true);
        return used;
    });
}
