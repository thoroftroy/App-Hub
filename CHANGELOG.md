# Wonderdesk Apphub changelog

## v0.11.0

- **Update without questions, through Shizuku.** Shizuku is a free app that lets apps you choose work with the rights of ADB, without root. Set it up once (Settings has the three steps) and App Hub hands updates straight to Android, in the foreground and in the background
- When Shizuku isn't running, for instance after a restart, App Hub installs the normal way and offers to start it
- If Android refuses an update, App Hub says why instead of trying another way

## v0.10.0

- **Fewer “Scan app” questions while updating.** They come from Google Play Protect, once for every new version of every app, and only you can pause them. Before a round of updates App Hub now offers to open the right page first, then updates everything in one go, and reminds you afterwards to switch Play Protect on again
- You can turn that offer off, or update anyway

## v0.9.1

- **Every question and name box follows your look.** Many of them had stock purple buttons, and stayed light in the dark looks

## v0.9.0

- An app that couldn't be checked no longer says "Up to date". It shows its version and that the check failed
- **Checking for updates says what it is doing.** It names the apps it is waiting for and what each request is at (asking GitHub, reading the answer, trying again). Tap Details for every app: the version found, how long it took, how much was read, or why it failed
- **No more hanging on the last app.** Once every app was checked it still waited, up to 8 seconds and without saying so, for app icons that were downloading one after another. Icons now load on their own afterwards
- When GitHub limits requests the count no longer stops partway: apps that were skipped are counted and say why

## v0.8.6

- Double-tap a word in any text box to select it, like everywhere else on the phone. Before, a double tap only moved the cursor

## v0.8.5

- Fixed the thin bright horizontal lines across the moving background: the strips of light were drawn overlapping by a pixel, so every strip edge showed. They now meet exactly and fade smoothly

## v0.8.4

- Rows that scroll sideways (chips, filters, tabs) now fade at the edge where there is more, show a small arrow you can tap, and nudge once when first shown, so it is clear there is more to scroll to

## v0.8.3

- More ? buttons: the settings that were not obvious now explain in a line or two what they do and why you might want them

## v0.8.2

- The Launcher's picture in App Hub now updates from its repo like every other app's, so a new Launcher icon shows up straight away instead of the old one

## v0.8.1

- The moving background holds still while Battery Saver is on, so it uses next to no power then. It still changes with what the app is doing

## v0.8.0

- The background has a box for each update waiting or downloading, and a stack builds at the bottom as the downloads arrive
- The background answers your finger: a tap sends rings out and pops what it lands on, and dragging or scrolling leaves a wake and stirs the scene. Saving, adding, deleting and finishing things send a wave of colour through it, and an error gives a red shudder
- The animated background now has a picture of its own behind everything: parcels drifting up. It is faint, so text stays easy to read
- Aqua changes far more through the day: a rose dawn, gold sunrise, turquoise morning, deep azure noon, warm afternoon, orange sunset, violet dusk and a real dark night with the moon shimmering through the water and glowing plankton. Now and then a cloud passes over and the light dims
- Super's space changes with the time of day too: a dark night with brighter stars, a rose dawn, teal morning, cobalt noon and a red and amber sunset
- Opening the app no longer sprays a burst of fast symbols across the background; celebrations are a gentle lift of a few symbols, and only for something you just did

## v0.7.0

- The background tells you how the suite stands: busy while it checks or installs, warm with falling arrows when updates are waiting, and a calm green with ticks when everything is up to date. Each finished install gets a little burst

## v0.6.9

- Cinema is gone: it is part of Memories, so it is no longer listed anywhere

## v0.6.8

- The symbols drifting in the background are smaller and fainter so they no longer crowd text; selected segments and chips are readable in every look (including Super); the warning banner at the top has a solid backing so its text is easy to read

## v0.6.7

- The animated background is now drawn directly on the screen at full sharpness instead of a small picture stretched up, so it is smooth and no longer looks pixelated; the grain over it is much subtler, and long tab names (like Feedback) shrink to fit instead of being cut off

## v0.6.6

- Cinema is no longer offered as a new install, because it is part of Memories now. Phones that still have Cinema see its final update

## v0.6.5

- At night the animated background gets a stronger wash, so text stays easy to read on dark scenes

## v0.6.4

- Each app's animated scene now has its own drifting symbols (maths signs in Abacus, notes in Echo, arrows in Wayfinder and so on), and the scene is a little clearer while text stays easy to read
- Animated backgrounds reworked after your report: they are drawn at a higher resolution and smoothly at 24 frames a second without slowing the app down, and no longer show horizontal lines

## v0.6.3

- Every app window now has the animated scene behind it, in the app's own colour (for example orange water in Abacus, green in Pulse, purple in Scribble), following your Aqua, Bliss or Super look and the real sunrise and sunset. Motion Reduced shows a still picture and Off turns it off

## v0.6.2

- App icons now come from each app's own repository, so new apps show their own icon before they are installed and changed icons appear without updating
- Fixed a gap above the keyboard in screens with a bottom tab bar: the tab bar now steps aside while you type, so you can see what you are writing

## v0.6.1

- Removed Relay from the list of suite apps

## v0.6.0

- Relay, the new all-in-one messaging inbox, is now listed for install and updates

## v0.5.23

- Checking for updates is much faster: every app is checked at the same time instead of one after another, and the pause between apps is gone

## v0.5.22

- New Wonderdesk apps now appear in the list by themselves, with their own icon, without needing a new App Hub: the list is read from the App Hub project online and saved for offline use

## v0.5.21

- Polaris, the Wonderdesk web browser, is now in the list: install it and keep it updated from here

## v0.5.20

- New setting: how often to check for updates (hour, 3 hours, 6 hours or day), hourly by default

## v0.5.19

- New setting: update on mobile data too, instead of waiting for Wi-Fi

## v0.5.18

- Text size and accent colour chosen in Control Room now apply here
- New Rotate with the phone switch in Settings

## v0.5.17

- Apps updated in the background now leave a notification listing each app, the version it came from and what changed
- The first time you open App Hub after background updates it shows which apps were updated, from which version to which, and the notes for each

## v0.5.16

- Loading screens now say what they are doing instead of showing a bare spinner
- Wording tidied so no sentence needs a dash

## v0.5.15

- Updates are fully built in again. Hourly GitHub checks with no outside services. The settings switch turns background checks off entirely

## v0.5.14

- Releases now push the phone at once when instant alerts are set up. Until then the hourly check still finds them
- Background checks are hourly again. The switch in settings turns them off entirely
- New Instant release alerts row in settings shows the state and the setup steps

## v0.5.13

- Checks run by themselves every 15 minutes. A tiny ping published with each release wakes the next check early so new versions surface without opening the app
- The update check survives a restart and an App Hub update. A new background row explains the battery setting that keeps checks running
- Opening App Hub still checks when the last check is a while ago

## v0.5.12

- Opening App Hub now checks for updates when the last check is a while ago, so new releases show up without tapping refresh

## v0.5.11

- Updates are found sooner: Apphub checks every hour, and tells you once as soon as a new version is out
- The update notification has an Update now button: tap it and every app updates in the background with progress shown, no need to open Apphub (on any network, even mobile data, since you asked)

## v0.5.10

- Ripple joins the suite: install your computer's terminal on your phone from here, and get its updates like every other app

## v0.5.9

- Widgets show a realistic preview in the widget list, so you can see what you're adding
- Fixed a crash when moving around with arrow keys or Tab while a screen was closing

## v0.5.8

- Settings › Updates has a shortcut to switch off Google Play Protect's “Scan app” prompts, so Update all really is one tap
- Lighter on the battery: in the Super look the drifting sparkles settle after a few seconds without a touch (the next tap wakes them), so a screen you're reading no longer redraws 25 times a second

## v0.5.7

- Changing the look in Control Room now restyles this app's widgets straight away, with no refresh or restart

## v0.5.6

- Widgets: choose the title colour in each widget's settings (automatic, white, dark, Aqua blue, Super pink or gold), on top of the background looks

## v0.5.5

- Widgets can now match your look: new Bliss blue and Super neon backgrounds, and “Match my Wonderdesk look” follows whatever Control Room is set to

## v0.5.4

- Fixes from a full round of stress testing on every screen

## v0.5.3

- Tap the tab you're already on to glide back to the top of its list
- New Updates widget: how many Wonderdesk apps have updates, which ones, and a Check button
- Nothing required stays hidden: if Android is blocking something the app needs, a slim banner says what and takes you straight to the switch, and Settings › Permissions and access lists everything with its state
- Updates install by themselves now, like Obtainium: Apphub uses Android's own installer session, so on Android 12 and newer an update to an app Apphub installed needs no taps (Android may ask once the first time)
- New setting: Install updates automatically. Apphub checks every 6 hours and, on Wi-Fi, downloads and installs updates in the background, then tells you what it updated

## v0.5.2

- Smoother everywhere: new screens, tabs and Settings ease in instead of snapping, and buttons, tabs, chips and switches give a light tap you can feel (following your phone's touch-feedback setting)
- Android's predictive back: the back gesture shows a live preview of where you're going
- Super look: tap sparkles now match Bliss Player: soft glowing sparks with trails, drifting rainbow colours and a faint aurora, instead of big solid circles

## v0.5.1

- Much faster and smoother: the app is now built optimised (the way Play Store apps are), so screens open quicker, scrolling is fluid and the APK is about a quarter of the size
- Screens and lists no longer decode pictures on the main thread, and skip redrawing parts that didn't change

## v0.5.0

- Packrat and Memories show their new icons
- Works properly in landscape: tabs move to a rail at the side so the content keeps its height, and screens that ran out of room now scroll
- If the app ever crashes it says so next time it opens and offers to send a report (only the error, app version and phone model, with file names and links removed). Turn on automatic sending in Control Room › Wonderdesk
- Lists can no longer crash when two items share a name

## v0.4.0

- Longer app descriptions are no longer cut off
- App icons are shown larger and sharper
- If the app ever crashes or freezes, a report goes to Control Room so it can be shared and fixed
- App icon art is larger and fills its tile without being cut off

## v0.3.1

- Release notes: every update shows what's new, and each app's page lists its version history
- Refreshed descriptions for every Wonderdesk app
- App icon redrawn so nothing is cut off: round icons fill the space, the rest sit on an Aqua tile
- Smoother and lighter on the battery: the window background no longer animates, tap effects sleep until you tap, and nothing ticks while the app is in the background
- Opening the app no longer waits on Control Room to read the suite look

## v0.3.0

- Renamed Wonderdesk Apphub; shows only Wonderdesk apps
- Fixed downloads failing with 404 and 403 errors: real file names are read from each release, and update checks are paced so GitHub never blocks them
- Downloads are checked to be the right app before installing
- Up-to-date apps show a green check
