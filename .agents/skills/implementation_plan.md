# Implementation Plan - Navigation Profile Icon Fix

This plan details the changes to display the user's active circular profile picture (or default/generic fallback) on the bottom navigation bar's settings tab icon on phone layouts, and on the navigation rail on tablet/TV layouts.

## Proposed Changes

### MainActivity

#### [MODIFY] [MainActivity.kt](file:///c:/Users/Anurag/Desktop/KoreanDrama/Korean_insta/app/src/main/java/com/seoulentertainment/app/MainActivity.kt)
- Move the observer for `homeViewModel.currentAccount` and `PremiumManager.profilePicLive` from `binding?.navRailView?.apply { ... }` block to the activity level (`this@MainActivity`). This ensures the observers are registered on the Activity lifecycle and will execute regardless of whether `navRailView` is visible or attached.
- Use `this@MainActivity.observeNullable` instead of `observe` to ensure the observers execute even if the account is initially null (e.g. guest mode or before the account is loaded).
- Improve `updateNavSettingsIcon` to support hierarchical fallback:
  1. Load the premium custom profile pic URL (`profilePicUrl`) if it is not empty.
  2. If loading the URL fails, fall back to the account's selected default avatar (`currentAccount?.image`).
  3. If there is no account or the default avatar fails, fall back to the generic blue avatar resource (`R.drawable.profile_bg_blue`).
  4. Ensure all fallbacks are loaded via Coil with `CircleCropTransformation` to keep them perfectly circular.

## Verification Plan

### Automated Verification
- Build the project using `./gradlew assembleStableDebug` to ensure there are no compilation errors.

### Manual Verification
- Deploy the app to a phone emulator or device.
- Log in and verify that the settings/profile tab icon in the bottom right corner shows the circular profile picture.
- Clear the custom image or log out and verify it falls back to the default blue watery planet avatar.
