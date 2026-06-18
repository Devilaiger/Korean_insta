# Checklist for Natively Fixing SomeTVProvider on New System

- [x] Modify `patch_plugin_imports.py` and `unpatch_plugin_imports.py` to skip `SomeTVProvider`
- [x] Keep `SomeTVProvider.kt` and `SomeTVPlugin.kt` natively on `com.seoulentertainment.app` (as ours is a new system plugin)
- [x] Override `mainPageCompat` in `SomeTVProvider.kt` instead of overriding `mainPage` directly
- [x] Make SomeTV's `search` function dynamic using `mainUrl`
- [x] Implement generic fallback mapping in `APIRepository.kt`
- [x] Update `HomeViewModel.kt` to use `apiRepo.mainPage` instead of raw `api.mainPage`
- [x] Update `TestingUtils.kt` to safely query `APIRepository.mainPage`
- [x] Build all local plugin extensions using `build_and_copy_all_plugins.py`
- [x] Compile and assemble the prerelease APK
- [x] Verify KTV tab loads SomeTV correctly and cache functions cleanly

this app is the forked version of the cloudstream but with different updates and goals 
    -like we are optmizing for korean dramas and insta that will server to only korean content
    - we rearranged the many layouts and added the new features which on app level not extension level 
    - many extensions are from the third-party repositories means we can't change them because of the runtime updates 
    - means our own extension sometv where we can and will make chanage for it's working and better system 
    - and all the update and working makes us closer to the phase 1 finished 

so make sure that when i told you to make new changes or fix something then make sure that your changes are like this 
    - when you are going to make any changes then first read the 50 above and 50 below lines and then read then ref that your 
        changes that , that snippet you are going to change how many function or works rely on that current snippet and then while adding the new change makes sure that new changes makes the old system and new system both works reliably and doesn't break the chain 
    - don't mess up with the code 
    - and make sure that you are not going to break the code 
    - don't add any new features 
    - don't remove any features 
    - for now we are just fixing the bugs and some random ui things and glitches and also verifying that all the extensions are giving the search results or workings ones must like castel tv provider