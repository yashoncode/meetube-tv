// Kids mode (issue #102): Home comes from YouTube Kids, and what plays next from that Home, asked as its TV app does and as a guest, so
// a child's videos stay out of the account's History and recommendations. On while its PIN is set (api/pins.ts kidsOn);
// what else the app has is closed in main.ts. No search: YouTube Kids answers none without a parent's sign-in.

import { all, dots, first, get, picture, Rows, Shelf, text, Video } from './feed.js';
import { WatchInfo } from './watch.js';
import { innertubeViaText } from './youtube.js';

var CLIENT = { clientName: 'TVHTML5_KIDS', clientVersion: '3.20231113.03.00' };
/** Its home's tabs: Shows, Music, Learning, Explore (named by its reply, in the language asked) */
var TABS = ['kgQCCAI%3D', 'kgQCCAM%3D', 'kgQCCAQ%3D', 'kgQCCAU%3D'];

/** The videos of Home as last asked, each once: all that Kids mode plays */
var shown: Video[] = [];

/** A request to YouTube Kids, its reply as text */
function kids(endpoint: string, body: { [key: string]: unknown }): Promise<string> {
    return innertubeViaText(endpoint, body, { as: CLIENT });
}

/** Home in Kids mode: a row for each tab of YouTube Kids' home (a tab that does not answer is left out; none did: the
 * first one's failure) */
export function kidsHome(): Promise<Rows> {
    var failed: unknown = null;
    return Promise.all(TABS.map(function (tab) {
        return kids('browse', { browseId: 'FEkids_home', params: tab }).then(function (reply) { return kidsRow(JSON.parse(reply)); }, function (e) {
            failed = failed || e;
            return null;
        });
    })).then(function (rows) {
        var shelves = rows.filter(function (s) { return !!s && s.videos.length > 0; }) as Shelf[];
        if (!shelves.length && failed) {
            throw failed;
        }
        var seen: { [id: string]: boolean } = {};
        shown = shelves.reduce(function (list: Video[], s) { return list.concat(s.videos); }, []).filter(function (v) {
            return !seen[v.id] && (seen[v.id] = true);
        });
        return { title: '', shelves: shelves, next: '' };
    });
}

/** The row of the tab a reply of its home has open (its playlists left out: their pages are YouTube's own) */
export function kidsRow(reply: any): Shelf {
    var open = (get(reply, 'contents', 'kidsHomeScreenRenderer', 'anchors') || []).map(function (a: any) { return a.anchoredSectionRenderer || {}; })
        .filter(function (a: any) { return !!a.content; })[0] || {};
    return { title: text(open.title), videos: all(open.content, 'compactVideoRenderer').map(videoOfKids) };
}

function videoOfKids(v: any): Video {
    return { id: v.videoId, title: text(v.title), channel: text(v.longBylineText) || text(v.shortBylineText), length: text(v.lengthText),
        info: dots([text(v.shortViewCountText) || text(v.viewCountText), text(v.publishedTimeText)].filter(function (part) { return !!part; })) };
}

/** A video's /next from YouTube Kids, as text */
export function kidsNext(id: string): Promise<string> {
    return kids('next', { videoId: id });
}

/** A video's details in Kids mode, from its reply, with what plays after it */
export function kidsWatch(id: string, reply: string): Promise<WatchInfo> {
    return (shown.length ? Promise.resolve(null) : kidsHome()).then(function () { return kidsWatchOf(JSON.parse(reply), after(id, shown)); });
}

/** The videos of Kids mode's Home after video id (one not among them: all), round to those before it. Not YouTube Kids'
 * own suggestions: after a video or two up to half of those were not made for children (2027-01-02) */
export function after(id: string, videos: Video[]): Video[] {
    var at = videos.map(function (v) { return v.id; }).indexOf(id);
    return videos.slice(at + 1).concat(videos.slice(0, Math.max(0, at)));
}

/** What the watch page shows: the video's title and channel, and related, the first of them next. No channel page,
 * comments, chat, description (it has links) or buttons of an account */
export function kidsWatchOf(reply: any, related: Video[]): WatchInfo {
    var meta = first(get(reply, 'contents', 'singleColumnWatchNextResults'), 'slimVideoMetadataRenderer') || {};
    var owner = get(meta, 'owner', 'slimOwnerRenderer') || {};
    return {
        title: text(meta.title), channel: text(owner.title), channelPage: null, channelHandle: '', avatar: picture(owner.thumbnail), subscribers: '',
        views: text(meta.collapsedSubtitle), age: '', published: '', likes: '', related: related, next: related[0] ? related[0].id : '',
        comments: '', commentCount: '', like: null, subscribe: null, chapters: [], chat: '', description: '', notes: []
    };
}
