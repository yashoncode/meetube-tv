<div align="center">

# MeeTube TV Changelog

Every MeeTube TV release, newest first. The phone app has its own changelog in [MeeTube](https://github.com/yashoncode/meetube/blob/main/CHANGELOG.md).

</div>


| Version | Released | Highlights |
| :-- | :-- | :-- |
| [**2.2.7**](#227) | 2027-01-02 | Kids mode, a video that plays on while you browse, a search for settings |
| [**2.2.5**](#225) | 2026-12-29 | A screensaver with your videos, PIN lock, night mode, search filters |
| [**2.2.0**](#220) | 2026-12-28 | A compact sidebar, 30 or 60 fps kept, times in descriptions, a faster Legacy |
| [**2.1.6**](#216) | 2026-12-24 | Downloads to watch with no internet, Trending back in Legacy, smoother live streams |
| [**2.1.5**](#215) | 2026-12-23 | New videos right away, your quality stays, builds for older, LG and Samsung TVs |
| [**2.1.1**](#211) | 2026-12-20 | Church live streams play, the clock is back in the player, louder videos |
| [**2.1.0**](#210) | 2026-12-19 | MeeTune, music in its own player, and MeeTune TV on its own |
| [**2.0.7**](#207) | 2026-12-18 | Two builds, a top bar that slides away, videos that load again |
| [**2.0.6**](#206) | 2026-12-17 | Sound right after a seek, the theme kept, new videos on coming back |
| [**2.0.5**](#205) | 2026-12-17 | Legacy mode: the 1.x app is back inside, one click away |
| [**2.0.3**](#203) | 2026-12-17 | Playlists without signing in, live streams fixed, casting from the phone back |
| [**2.0.2**](#202) | 2026-12-16 | A mini player, zoom, smoother scrolling, MeeTube look by default |
| [**2.0.0**](#200) | 2026-12-12 | A new app: themes, a floating sidebar, faster everywhere |
| [**1.1.7**](#117) | 2026-12-08 | An equalizer, quicker Shorts, smoother scrolling, a spinner picker |
| [**1.1.5**](#115) | 2026-11-29 | A sidebar icon rail, search filters with Shorts, live streams fixed |
| [**1.1.2**](#112) | 2026-11-21 | Videos start twice as fast, a foldable Subscriptions list, Arabic fixed |
| [**1.1.1**](#111) | 2026-11-14 | Its own home on GitHub, the player's clock lines up with the title |
| [**1.1.0**](#110) | 2026-11-13 | Videos open almost at once, glowing focus, AV1, lighter on memory |
| [**1.0.0**](#100) | 2026-11-05 | First stable: in-app updates, Shorts player, faster starts |
| [**0.0.1** Beta](#001-beta) | 2026-11-03 | First beta |


## 2.2.7

> **Kids mode, and a player set up your way**<br>
> 📅 2027-01-02 · closes #86, #87, #88, #89, #90, #91, #92, #93, #94, #95, #96, #98, #99, #102

![What is new in 2.2.7: Kids mode, a video that plays on while you browse, a search for settings, signs on the picture, a Material theme](https://raw.githubusercontent.com/yashoncode/meetube-tv/main/.github/assets/meetube/tv227_release.webp)

### New

- **Kids mode** shows only videos from YouTube Kids, with no search, Shorts, comments or channels (#102). Leaving it takes a PIN you choose. Turn it on in Settings, Account & phone. Keep the PIN in mind: without it, the only way out is clearing the app's data.
- **Keep watching while you browse**: the video plays on in the corner while you search or open its channel (#87, #89). Play brings it back, Stop closes it. Turn it on in Settings, Screens, Keep playing while you browse.
- **Find a setting**: type a word and every setting about it is listed. It is the first entry in Settings, and a red dot marks settings that are new.
- **Signs on the video**: a thin progress line, a pause sign and the speed, all while the player's controls are hidden. Pick the ones you want in Settings, Screens.
- **A Material theme**, in purple with rounder shapes. It is in Settings, Theme.
- **Jump as far as you like**: from 3 to 60 seconds, with its own length for jumping back. Press twice for chapters can be turned off, so quick presses keep jumping.
- **Keep the speed** you chose for the next videos too, in Settings, Playback.
- **OK button**: choose what OK does in a playing video (#98).
- **Comments beside the video**, with the video made smaller to fit, in Settings, Screens (#93).
- **More buttons for your remote**: the description, mini player, zoom, the video's channel and a jump to the highlight SponsorBlock users marked (#88). Set them in Settings, Remote.
- **More filters**: hide videos with few views, old videos and past live streams. Watched videos can leave Watch later by themselves. The age filter needs YouTube in English.
- **Mute censored words**, and switches for YouTube's automatic chapters and dubs.
- **Shorts quality** has its own setting (#94), tiles can have HD pictures at every size (#95), and News and Live can go in the sidebar (#96).
- **Your channels** lead Home when nobody is signed in, thanks to rgnldo (#100).

### Changed

- The skip button of SponsorBlock is much smaller (#90), and some kinds can be skipped without asking while the others still ask (#91).
- On Auto quality, a video that keeps stopping to load goes down a step for 10 minutes (#98).
- The row you are on in Settings has a softer colour.

### Fixed

- Home and other screens get new videos when you come back to them (#99).
- Times of live streams follow the TV's time zone (#98).
- LG TVs: a video no longer stays cropped after one of another shape, such as a Short (#86, #92). I have no LG TV to try it on, so tell me how it runs on yours.
- Play and Stop work again for a video in the corner.
- Titles of pages in Settings no longer sit under the Settings button.

### Legacy

- Hide videos with few views or old ones. Both need YouTube in English.
- Mute censored words, and switches for YouTube's automatic chapters and dubs.
- The newest playback fixes.

## 2.2.5

> **A screensaver with your videos, and a PIN for each profile**<br>
> 📅 2026-12-29 · closes #72, #77, #79, #81, #82, #83, #84, #85

![The new screensaver: a big clock over recommended videos](https://raw.githubusercontent.com/yashoncode/meetube-tv/main/.github/assets/meetube/tv225_screensaver.webp)

[Watch it as a video](https://github.com/yashoncode/meetube-tv/releases/download/tv-v2.2.5/MeeTubeTV_2.2.5_screensaver.mp4)

### New

- **Screensaver**: like a phone's lock screen, with a big glassy clock and your recommended videos passing by. Press OK twice to play the one showing. OK once or Back closes it. Off until you pick a time in Settings, Add-ons, Screensaver.
- **PIN lock**: a profile can open only with its PIN, and each profile can have its own. Set it in Settings, Account & phone.
- **Night mode** makes speech and quiet sounds louder while loud scenes stay as they are, so the volume can stay low (#84). It is in Settings, Playback and in the player's menu, on Android TV. Off until you turn it on.
- **Search filters**: type, upload date, duration and order. A channel page has its own Search button, which finds only that channel's videos.
- **Yandex voice-over** translates a video and speaks over it, in Russian, English or Kazakh, thanks to Adam Katz (#83). Android TV only, off until you turn it on in Settings, Add-ons.
- **More rows on the TV's home screen**: Music, Movies, Gaming, Sports, News, Live and Podcasts, in Settings, Screens (#81). Google TV does not show rows from apps like this one.

### Changed

- **Songs go on with songs**: the first row under a song is YouTube's own mix of it, and the next song comes from there (#77, #85). It also works for a song opened from a link, your phone or the TV's home screen.
- **The search bar can stay hidden** for good, with Search in the sidebar. Turn it on in Settings, Screens, Auto-hide (#81).
- **Samsung TVs** load more of a video ahead and have Buffer size in Settings. The voice key that could not work there is gone (#79). I have no Samsung TV to try these on, so tell me how they run on yours.
- Trending is translated in Polish.

### Fixed

- Home no longer turns HDR bright while you browse, and the TV leaves HDR as soon as you close an HDR video, thanks to Adam Katz (#82).
- Long lists in Settings, such as App language, open with much less of a freeze (#72, #79).

### Legacy

- The TV comes back in the phone's cast list by itself after Wi-Fi drops or standby.
- Songs opened from a link or your phone go on with songs too.
- Some videos start sooner, and live streams use less memory.
- Not interested works when YouTube gives no reasons, and no longer removes a video when it could not be sent.
- Background playback shows the video's title when you opened it from a link.

## 2.2.0

> **A compact sidebar, and a player that does what you expect**<br>
> 📅 2026-12-28 · closes #71, #75, #76, #78, #80

### New

- **Compact sidebar**: a small button with the screen's icon and name takes the place of the icon strip, so videos get the full width. The sidebar opens over the screen as a rounded panel. Off until you turn it on in Settings, Screens.
- **Plain glass**: the top bar, its pills and the clock use the same simple see-through glass as the sidebar. Off until you turn it on in Settings, Theme.
- **Times in descriptions**: pick a line that starts or ends with a time and the video plays from there (#80).
- **Audio track in Shorts**: when a Short has more than one, choose it under More (#76).
- **Dolby sound** can be chosen on Android TV boxes that can play it or pass it to a receiver, in Settings, Playback, Audio codec. Auto stays on AAC (#39). I have no Dolby receiver to try it with, so tell me how it sounds on yours.

### Changed

- **30 or 60 fps stays**: pick 720p and the next videos stay at 30 fps, pick 720p60 and they stay at 60. A video that has only 60 fps at that quality still plays (#71).
- **Back while paused** first hides the text and shows the full picture. The next Back leaves the video.
- **Previous video**: press Down, then Left. If the video has played for a while, the first press starts it again and the second goes to the video before.
- **Live streams** can go above 1080p when you are signed in and YouTube offers it to your account (#73). The picture may stop for a moment as it changes.
- Tiles show a small play icon beside the view count. Settings, Screens, Views on tiles has the other styles, or hides the count.
- Auto scroll in Shorts is off until you turn it on.
- Russian and Ukrainian are up to date again, thanks to yursub (#75, #78).

### Fixed

- The first video shown below the player is now the one that plays next.
- Changing the speed no longer blacks out the screen or drops the quality.
- The sound stays right after a jump while a video plays at another speed.
- Holding OK no longer starts the video on slow TVs.
- The "OK to skip" notice no longer stays on the screen after you close a video.

### Legacy

- Videos open faster, and long videos keep playing when their link runs out.
- Live streams start and seek better.
- The player shows the number of comments.
- Channels you block stay blocked, and one press marks a video Not interested.

## 2.1.6

> **Downloads: watch with no internet**<br>
> 📅 2026-12-24 · closes #70

### New

- **Downloads**: keep a video on your Android TV and watch it with no internet (#70). Hold OK on a video and choose Download, then find it under Downloads in the sidebar. Pick the quality in Settings, Playback, Download quality. Live streams, members only and age restricted videos can't be downloaded, and downloads have no subtitles yet.
- **Trending in Legacy** works again, with YouTube's charts for your country, the same as in Standard. YouTube closed the page it used before. If you don't see it, turn it on in Legacy's Settings, General, Tabs and sections.

### Fixed

- Live streams no longer freeze after you jump back.
- A jump made just as a video starts again after an error lands where you chose.
- The time a video ends sits inside the clock's pill, keeps moving while paused and no longer covers the volume. The clock is easier to read over bright videos.
- LG TVs with webOS 1 and 2: videos no longer go black or stop near the end or after a jump back, silent previews no longer restart the app, and leaving a video with Back no longer hangs the TV.

## 2.1.5

> **New videos right away, on more TVs**<br>
> 📅 2026-12-23 · closes #34, #62, #64, #65, #69

### New

- **More TVs**: a Legacy build for older TVs with Android 4.2 to 5.0, and first builds for LG (webOS) and Samsung (Tizen) TVs.
- **Mouse and air mouse**: click, scroll and point anywhere in the app (#62). In Legacy, one click opens a video and the wheel moves through the rows.
- **Country**: choose the country YouTube's rows, search and charts are for, in Settings, Language & subtitles (#67).
- **Clean picture**: pause and jump without the controls over the video.
- **Subtitle colours**: any colour for the text, its background and its outline, as see-through as you like.
- **Long titles**: a title too long for its tile can unfold or scroll while you rest on it.
- **Slide animations** can be turned off, which helps slow TVs.
- **Player buttons** can hide Previous and Next too. The remote's own keys and autoplay still work.
- **Performance mode** in Legacy, for slow TVs: no glow, zoom, blur or motion. It is on by itself on Android 4.

### Changed

- **The quality you pick stays** for the next videos, also after a restart. Auto is in the same list (#64).
- The player's buttons hide after 5 seconds without a key. Settings, Screens can make it 3 to 15 seconds, or never (#61).
- Tiles say "20K views" and not just "20K". Settings, Screens can bring the number alone back, or hide it.
- MeeTube's rows on the TV's home screen show each video's length, views and date (#63).
- Recent searches include the ones from your other devices.
- The like and comment counts on Shorts sit beside their icons and stay readable on bright videos.

### Fixed

- Home and Subscriptions show new videos as soon as the app opens (#34).
- Settings no longer stutters while you hold Up or Down on slower TVs (#69).
- The top bar follows the theme you pick (#65).
- Videos you watch no longer go missing from History, and Watch later refreshes by itself.
- A video refused for your country is asked for one more way before the message shows. One blocked for your internet connection stays blocked (#67).
- MeeTune: songs, lyrics and artists match better, and a song that stops gets a fresh link and plays on. Its settings are fully translated, and Discover and Explore no longer share a name in some languages.
- Legacy: fewer videos that stop, button names no longer cover the seek bar, and the row of topics ends in a round edge.

## 2.1.1

> **Church live streams play, and the clock is back**<br>
> 📅 2026-12-20 · closes #47, #48, #49, #50, #51, #52, #56, #57, #58, #59

### New

- The clock is back in the top corner of the player. It shows with the controls, and Settings can move it, keep it on all the time or turn it off. In Legacy its switch is in Settings, Player, Misc too.
- **Volume boost**: videos and music play louder without distortion. It is on at 150 % in MeeTube TV and MeeTune, and goes up to 300 % (#59).
- **Player buttons**: hide the ones you don't use (#58).
- **Auto frame rate**: the TV's refresh rate follows the video's (#56).
- **Buffer size**: load more of a video ahead, for TVs where 4K stops to load (#57).
- **Back twice to leave**: the first Back asks, the second leaves the video. Off until you turn it on (#52).
- **Info bar text**: how solid the channel, views and age over a video are.
- Channels you mark as AI can be sent to AiSList for review. Off until you turn it on.

### Changed

- The watch page ends with Info, Search and Home (#47).
- Shorts and next videos start quicker, and a Mix plays on to its next songs.
- The Watch later shortcut pressed again takes the video off the list.
- The app opens in its own colour and not in black.

### Fixed

- Live streams with rewind turned off play, church services among them. They stayed stuck when you were signed in, and in Legacy.
- Live streams go back up to 1440p and 4K after a stall (#51).
- The focus ring stands still on YouTube's own themes (#48), and the rows lag less (#49).
- A touch or an air mouse wakes MeeTune's dimmed screen (#50).
- Legacy: a video moves to another server instead of stopping when one refuses, previews play in the thumbnails on older Android, a channel's uploads keep loading with Shorts hidden, and backups work on newer Android.
- Arabic: better texts in Legacy, thanks to @y4hya3 (#46), and 1.5 hours no longer reads as one hour.

## 2.1.0

> **MeeTune, music on the big screen**<br>
> 📅 2026-12-19 · closes #42, #43, #45

<img src="https://raw.githubusercontent.com/yashoncode/meetube-tv/main/.github/assets/meetube/tune_showcase.webp" width="100%" alt="MeeTune, music in five cards: Now playing, Search, Discover, Party, Lyrics">

### New

- **MeeTune**, music in a player of its own: synced lyrics, Discover with a weekly mix and new releases from your artists, song radios, your playlists and liked songs, and a Party where friends scan a code and add songs from their phones. It is an optional download from the logo menu, right under Legacy mode, and from Legacy's account menu. It uses your MeeTube account and MeeTube's three themes, and the screen dims the same way.
- **MeeTune TV**, the same music app on its own, for TVs that only want music: Downloader code **2411970**. It signs in with a TV code.
- Legacy has Update MeeTune in the account menu.
- Trending is in the sidebar, with YouTube's charts for your country (#45).
- The quality list shows each quality's codec and bitrate, and a new setting puts the time the video ends under the player's clock (#42).
- Legacy: subscribe next to the channel in the player, the channel on its own line under thumbnails (the old look is in Settings), Settings in Polish, and SmartTube 32.99 underneath.
- The search glow can be turned off.

### Fixed

- The home screen logo changes when you leave the app with Back, not only with Home (#43).
- Only one keyboard shows when the TV's own keyboard is on.
- Glass icons fill the whole button.

## 2.0.7

> **Two builds, a top bar that slides away**<br>
> 📅 2026-12-18 · closes #37, #38, #40, #41

### New

- Two builds of each version: **Standard**, small, for every TV, and **with_legacy**, with Legacy mode inside. Either one installs over the other and keeps your sign-in and settings.
- Settings, About, Update asks which build you want, and on Standard the logo menu has Get Legacy mode.
- The search bar, the categories and the clock slide away as you scroll down the rows, and come back on the first row. Scrolling is smoother with them out of the way.
- The player's quality tag names the audio too: AAC, Opus, 5.1, Dolby Digital.

### Fixed

- Videos load again by themselves when YouTube keeps failing on a connection that works, no need to restart the app.
- History and Liked videos show what you just watched or liked.
- The screen can sleep again when no video is playing.


## 2.0.6

> **Sound right after a seek, the theme kept**<br>
> 📅 2026-12-17 · closes #34, #36

### Fixed

- Sound comes back right away after a seek, together with the picture.
- The theme you pick stays after the app restarts, instead of showing as none.
- New videos show when you come back to the app, no need to close it.

### Changed

- Polish for the skip notice on the player and the rest of Settings.


## 2.0.5

> **Legacy mode**<br>
> 📅 2026-12-17 · closes #19, #23, #30, #31, #32

### New

- Legacy mode: the 1.x app, brought up to date, is inside MeeTube TV. Press the logo or your profile picture and pick Legacy mode, right below Edit sidebar. In Legacy mode, Normal mode in the account list brings you back. Each mode keeps its own settings and accounts.
- Settings can be saved to a file and restored.
- Voice search inside a video, and it can be put on any button.

### Changed

- Background audio keeps playing when another app opens.
- Shorts use a size old TVs can play.


## 2.0.3

> **Playlists without signing in, live streams and casting fixed**<br>
> 📅 2026-12-17

### New

- Without signing in: Subscribe to channels, Save videos to Watch later or to playlists of your own, all kept on the TV. Subscriptions, Library, Watch later and Playlists show them, and hold OK on a video to save it.
- Jump length in Settings: how far Left and Right jump in a video, from 5 to 60 seconds.
- A new subtitle style: Sentence by sentence.
- New languages: Hebrew, Urdu, Persian, Hindi, Bengali and Thai.

### Changed

- Each row on Home has more videos.
- The News chip and the clock's date are in the app's language.

### Faster

- Videos start faster when signed in.

### Fixed

- Live streams that would not play, church and parish streams among them, play again.
- Casting from the phone works again: the TV shows its code to connect.
- Font, icons and the floating sidebar stay as you set them on Home.
- The preview of a focused video sits in the right place on 4K TVs.


## 2.0.2

> **A mini player, zoom and smoother scrolling**<br>
> 📅 2026-12-16 · closes #14, #15, #16, #17, #18, #23, #27, #28, #29, #30

### New

- A mini player: the button next to Settings in the player keeps the video playing in a corner while you browse. Play brings it back to the whole screen and Stop closes it. Settings, Previews, Mini player can open it with Back too, or hide the button.
- Zoom in the player's settings: fit, fill, stretch or zoom in.
- Background audio keeps a video's sound going after Home.
- Playback speed from 0.25x to 4x, kept per channel or per video.
- Live chat as flying comments (danmaku), and opacity for the chat's bubbles, panel or strip.
- Subtitle colour and background in Language & subtitles.
- 12 hour time, and the time left in the progress bar.
- MeeTube rows and cards on the Android TV home screen.
- Any remote button can be a shortcut, gamepad A and B work as OK and Back, and the voice assist key opens voice search.
- Add playlists and channels to the sidebar from the hold OK menu. Edit sidebar deletes them and scrolls when the list is long, and the pins from 1.x come back.
- Hold OK on a video to play its whole row from there, and OK on Home in the sidebar refreshes it.
- Typing with a USB keyboard on Search and Settings.
- Support MeeTube in Settings, About, with the donation codes.
- New languages: Arabic, read right to left, and Chinese in three scripts.

### Changed

- The MeeTube look is the default theme.
- The focused card's colour panel is the same height on every card, its ring runs straight into it, and the ring pops as the focus lands.
- Subscriptions puts channels with new videos first, and its channel search is back.
- The clock over a video shows only with the player's controls.

### Faster

- Smoother scrolling on Home and every row.
- The app starts faster.

### Fixed

- AV1 plays on older LG TVs, and playback is steadier.
- The picture fills the screen again after picture in picture is expanded.
- The theme stays after a restart.

### ✅ Issues resolved

| Issue | What changed |
| :-- | :-- |
| [#14](https://github.com/yashoncode/meetube-tv/issues/14) | Subscriptions puts channels with new videos first |
| [#15](https://github.com/yashoncode/meetube-tv/issues/15) | Zoom: fit, fill, stretch or zoom in |
| [#16](https://github.com/yashoncode/meetube-tv/issues/16) | Zoom in the player's settings |
| [#17](https://github.com/yashoncode/meetube-tv/issues/17) | Gamepad A and B work as OK and Back |
| [#18](https://github.com/yashoncode/meetube-tv/issues/18) | Subtitle colour and background |
| [#23](https://github.com/yashoncode/meetube-tv/issues/23) | The picture fills the screen after picture in picture is expanded |
| [#27](https://github.com/yashoncode/meetube-tv/issues/27) | Background audio after Home |
| [#30](https://github.com/yashoncode/meetube-tv/issues/30) | The theme stays after a restart |
| [#28](https://github.com/yashoncode/meetube-tv/issues/28) | Simplified Chinese |
| [#29](https://github.com/yashoncode/meetube-tv/issues/29) | Live chat as flying comments |

## 2.0.0

> **A new app**<br>
> 📅 2026-12-12

MeeTube TV is rebuilt from the ground up. Your account comes over from the old version by itself, no new code to enter, and updates come from inside the app (Settings, About, Update).

### New

- A new look with themes, fonts, backgrounds and a clock in your own style.
- The MeeTube theme follows the video in focus: the page and the card take its colours.
- A floating glass sidebar on every screen, with History, Watch later and Playlists of their own after Library.
- Gaming, Music and Sports moved from the sidebar to the pills on top of Home.
- Search opens with a coloured glow round the screen, and its keyboard has a microphone key for voice search.
- SponsorBlock asks before skipping again: a notice shows while a part plays and OK skips it. Settings, SponsorBlock, When a part comes switches it to skip at once.
- The logo gets a ring in Google's colours when it has focus.
- Shorts fill the screen top to bottom, with an Auto scroll option in the Shorts menu.
- An equalizer and spatial sound, picture in picture, and YouTube links from other apps open here.
- H.264 by default on 1080p or smaller screens, and the screen stays on and dims when idle.

### Changed

- Library shows its rows without the coloured category cards on top.
- One APK for every TV and box.

## 1.1.7

> **Sound and speed**<br>
> 📅 2026-12-08 · closes #11, #12

### New

- An equalizer and spatial sound in the player, with an equalizer button next to dislike.
- Pick the loading spinner in Settings, Main UI: eight styles, with Frosted cookie as the new default.
- A Settings switch turns off the glow effects.
- New language: Belarusian.

### Faster

- Shorts: the next short is set up while the one before it plays, so pressing down starts it in well under a second.
- The Shorts page fills in at once instead of waiting several seconds for more of your shorts.
- Smoother scrolling on Home and every grid: the row fades are drawn by the GPU, new rows no longer stall, and thumbnails scrolled back into view show at once.
- Videos start faster: the signature solver stays loaded between videos and the TV sign-in token is kept between launches.

### Fixed

- Search suggests words while you type again, and a Settings switch hides them.
- Live streams stall and drop out less.
- A short hiccup no longer reloads the video: the automatic fix waits until a video has played for a minute and never runs while it is paused.
- The screensaver dims the screen while a muted card preview plays.
- The sidebar's glass fits its labels again, and focused cards in grids no longer cover the row below.

### ✅ Issues resolved

| Issue | What changed |
| :-- | :-- |
| [#11](https://github.com/yashoncode/meetube-tv/issues/11) | A Settings switch turns off the glow effects |
| [#12](https://github.com/yashoncode/meetube-tv/issues/12) | Search suggestions show again while you type, with a switch to hide them |

## 1.1.5

> **A new sidebar**<br>
> 📅 2026-11-29 · closes #8, #10

### New

- The closed sidebar stays on screen as a rounded rail of icons, and opening or closing it slides the rows across as one piece. Settings has a switch to hide the rail so the rows get the whole width.
- The top buttons, the Home chips and the clock share one bar, with the clock in a glass pill. Settings can show the app icon next to it.
- Search: filter pills above the results for All, Videos, Shorts, Live, Channels, Playlists and Movies.
- Search: a frosted glass search field, mic and settings buttons, with the results right under the search bar.
- A row's More item is a glass button instead of an empty card.
- Cloudflare DNS in Settings, General.

### Changed

- Search no longer shows a row of suggested words while you type.
- Settings opens without the sidebar.
- A new UPI QR picture on the donation page.

### Faster

- Videos start a little faster.

### Fixed

- Live streams play again instead of showing only a still picture.
- Home chips no longer run under the clock in longer languages like Spanish.
- The latest playback fixes from SmartTube, up to its 32.85 (2026-11-28).

### ✅ Issues resolved

| Issue | What changed |
| :-- | :-- |
| [#8](https://github.com/yashoncode/meetube-tv/issues/8) | Cloudflare DNS in Settings, General |
| [#10](https://github.com/yashoncode/meetube-tv/issues/10) | Live streams play again instead of showing only a picture |

## 1.1.2

> **Quicker to play**<br>
> 📅 2026-11-21 · closes #1, #4, #5

### New

- Subscriptions: the channel list folds down to round avatars when you move into the videos, so the videos get the whole width, and opens again when you come back to it. Settings has a switch to keep it open.

### Faster

- Videos start about twice as fast from a card, and about three times as fast right after you open the app.

### Fixed

- The sign-in QR code opens Google's own sign-in page, so signing in works where youtube.com is blocked.
- Signing in with a code shows the code again.
- Arabic no longer breaks the sidebar, the top bar or the player's controls.
- Subscriptions: the focused channel is no longer cut off on its right, the list keeps clear of the open sidebar, and the top bar no longer covers the channel filter.
- The latest playback fixes from SmartTube, up to its 32.80 (2026-11-21).

### ✅ Issues resolved

| Issue | What changed |
| :-- | :-- |
| [#1](https://github.com/yashoncode/meetube-tv/issues/1) | Arabic no longer breaks the sidebar, the top bar or the player |
| [#4](https://github.com/yashoncode/meetube-tv/issues/4) | The Subscriptions channel list folds to avatars, with a switch to keep it open |
| [#5](https://github.com/yashoncode/meetube-tv/issues/5) | The sign-in QR code works where youtube.com is blocked |

## 1.1.1

> **Its own home**<br>
> 📅 2026-11-14

### Changed

- MeeTube TV has its own home now, [yashoncode/meetube-tv](https://github.com/yashoncode/meetube-tv): updates come from there, and Feedback, Releases and Source code open it.
- Home: bigger video cards set closer together, a bigger clock and category chips, chips in the order Home, Music, Sports, Gaming, News, Kids, LIVE.
- Card previews on Home are off by default (turn them back on in Settings).
- The player's controls are a little smaller (the seek bar keeps its size), with arrows showing when more buttons are hidden left or right.

### Fixed

- The player's clock lines up with the first line of the video title.
- The sidebar glass reaches the bottom of the screen.
- The category chips on Home no longer flicker.
- A focused Shorts card no longer runs into the row below it.

## 1.1.0

> **Faster and lighter**<br>
> 📅 2026-11-13

### New

- Videos open almost at once: half a second after you rest on a video card (Home, Search, Channel), MeeTube TV loads that video in the background, so OK only has to start the player. On a 1 GB TV a video now starts in about a second instead of three and a half.
- The focused card glows: a white ring around it and a lit title area, so you always see where you are.
- AV1 video on TVs that decode it in hardware: about 30% smaller than VP9 for the same picture, so videos start sooner and stall less. TVs on the old VP9 default move to AV1 once; a quality you pick later stays.
- SponsorBlock asks before skipping a segment instead of skipping on its own. Saved skips switch to asking once; a skip you pick after that stays.
- Home chips are one segmented track (pills in Settings), the heart sits beside the clock in the top bar, and videos start right after the sidebar.
- A simpler player: no panel behind the controls, and the quality is a pill under the clock.
- The mouse wheel scrolls like the D-pad.
- A new UPI QR code on the donation page.

### Faster and lighter

- About 50 MB less memory while a card preview or a video plays: the hidden browser that makes YouTube's security token closes as soon as the token is made.
- Card previews keep a small buffer of their own instead of the player's.
- Opens faster after an install or update: startup code is compiled ahead of time.

### Fixed

- No more stops with "PoToken attestation failed": while YouTube is still checking the token, the video keeps playing.
- Opening a link while the player closes no longer crashes the app.
- The clock pill on the signed-out Playlists and My videos pages no longer gets a second heart and an empty grey dot.
- The latest playback fixes from SmartTube, up to its 32.74 (2026-11-12): fewer retries on stream errors, live streams resume at the right position, empty rows are hidden, a crash fix on some Android 8 TVs (XGIMI), and new translations including Malay.

## 1.0.0

> **First stable**<br>
> 📅 2026-11-05

### New

- In-app updates: MeeTube TV finds its own new versions and installs them (About > Check for updates, or automatically). It reads only MeeTube TV releases, never the phone app's.
- Shorts: a Shorts player. The short plays in a rounded 9:16 card with its colours as ambient light on both sides, a progress line, and the title, channel and stats beside it. Up and down page through shorts, OK pauses.
- Shorts feed picked for your account: the Shorts tab and the next short after a row come from the Shorts on your Home, 16 at a time, loaded ahead while you watch. Signed out, it is the regular Shorts feed.
- Videos start sooner: playback begins once half a second is buffered and recovers from a stall at a second and a half. The video buffer is High by default (installs still on the old Medium move to High once).
- Cards: the focused video card is bigger, with wider gaps so it never covers the cards beside it. Settings cards keep their size and spacing, two rows as before.
- Home rows fade at both ends, starting at the card line, and the focused first card is never cut.
- Home: Kids, Sports, Live, Gaming, News and Music are glass pills at the top of Home. Home opens with focus on the first video.
- Subscriptions: channels are round avatars on glass pills, with an All item first for every channel's latest videos.
- Sidebar: a roomier floating glass panel; the focused item is a raised glass key that tilts in with a glint.
- Top bar: the clock, logo and buttons share one height, and an optional "Hey, name" greeting (User interface settings, off by default).
- Player: buttons in the order play, previous, channel, next, comments, like, dislike, repeat, quality, then the rest. Like and dislike counts sit on their buttons, and a switch turns off the glass outline on the controls.
- The glow ring spinner everywhere a spinner shows.
- About: Donation shows the international and India (UPI) QR codes side by side.

### Changed

- Settings: User interface drops colour schemes, the old channels look and a duplicate titles switch. Search and Subtitles are one page.


## 0.0.1 Beta

> **First beta**<br>
> 📅 2026-11-03

MeeTube TV brings MeeTube's glass design and its own tuning to Android TV and Google TV, and installs as its own app.

### New

- Home: a frosted glass sidebar that hugs its items, with a focus pill that glides between them and MeeTube icons for every section.
- Explore opens with a staggered slide.
- Cards: frosted rounded time pills, and Shorts show their length.
- Search: the screen's edges light up in Siri's colours when Search or voice search opens, and your words glow as you type.
- Player: a minimal glass look, with the title and channel at the top and quality and clock top right.
- One frosted panel at the bottom of the player: position and length, a white seek bar with a glowing knob, the time left, then one row of buttons.
- The buttons run play / pause, previous, next, comments, like, dislike and then the rest.
- Outlined like and dislike icons in the video description.
- Quicker control fades.

### Fixed

- Settings no longer spins forever.
- The suggestions row no longer peeks out under the player panel.

### Good to know

- This beta has no in-app updates: get new versions from Releases.
- Built on [SmartTube](https://github.com/yuliskov/SmartTube) by @yuliskov, as of 2026-11-03.
