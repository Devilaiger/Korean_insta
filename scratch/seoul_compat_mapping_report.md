# SeoulEntertainment Base App & Compatibility Layer Mapping Report

This report maps the classes in the `seoulentertainment` base app library to the compatibility layer, identifying what is covered, what is left unmapped, and which classes are missing but required by active extensions.

---

## 1. Mapped Classes
**Count: 164**

These classes in the base app `com.seoulentertainment.app` have a matching compatibility definition in `com.lagradost.cloudstream3`:

| SeoulEntertainment Class | Compatibility Layer Class | Status |
| :--- | :--- | :--- |
| `com.seoulentertainment.app.Actor` | `com.lagradost.cloudstream3.Actor` | Mapped |
| `com.seoulentertainment.app.ActorData` | `com.lagradost.cloudstream3.ActorData` | Mapped |
| `com.seoulentertainment.app.ActorRole` | `com.lagradost.cloudstream3.ActorRole` | Mapped |
| `com.seoulentertainment.app.AnimeLoadResponse` | `com.lagradost.cloudstream3.AnimeLoadResponse` | Mapped |
| `com.seoulentertainment.app.AnimeSearchResponse` | `com.lagradost.cloudstream3.AnimeSearchResponse` | Mapped |
| `com.seoulentertainment.app.AudioFile` | `com.lagradost.cloudstream3.AudioFile` | Mapped |
| `com.seoulentertainment.app.CloudStreamApp` | `com.lagradost.cloudstream3.CloudStreamApp` | Mapped |
| `com.seoulentertainment.app.CommonActivity` | `com.lagradost.cloudstream3.CommonActivity` | Mapped |
| `com.seoulentertainment.app.DubStatus` | `com.lagradost.cloudstream3.DubStatus` | Mapped |
| `com.seoulentertainment.app.Episode` | `com.lagradost.cloudstream3.Episode` | Mapped |
| `com.seoulentertainment.app.EpisodeResponse` | `com.lagradost.cloudstream3.EpisodeResponse` | Mapped |
| `com.seoulentertainment.app.ErrorLoadingException` | `com.lagradost.cloudstream3.ErrorLoadingException` | Mapped |
| `com.seoulentertainment.app.HomePageList` | `com.lagradost.cloudstream3.HomePageList` | Mapped |
| `com.seoulentertainment.app.HomePageResponse` | `com.lagradost.cloudstream3.HomePageResponse` | Mapped |
| `com.seoulentertainment.app.LiveSearchResponse` | `com.lagradost.cloudstream3.LiveSearchResponse` | Mapped |
| `com.seoulentertainment.app.LiveStreamLoadResponse` | `com.lagradost.cloudstream3.LiveStreamLoadResponse` | Mapped |
| `com.seoulentertainment.app.LoadResponse` | `com.lagradost.cloudstream3.LoadResponse` | Mapped |
| `com.seoulentertainment.app.MainAPI` | `com.lagradost.cloudstream3.MainAPI` | Mapped |
| `com.seoulentertainment.app.MainActivity` | `com.lagradost.cloudstream3.MainActivity` | Mapped |
| `com.seoulentertainment.app.MainPageData` | `com.lagradost.cloudstream3.MainPageData` | Mapped |
| `com.seoulentertainment.app.MainPageRequest` | `com.lagradost.cloudstream3.MainPageRequest` | Mapped |
| `com.seoulentertainment.app.MovieLoadResponse` | `com.lagradost.cloudstream3.MovieLoadResponse` | Mapped |
| `com.seoulentertainment.app.MovieSearchResponse` | `com.lagradost.cloudstream3.MovieSearchResponse` | Mapped |
| `com.seoulentertainment.app.NextAiring` | `com.lagradost.cloudstream3.NextAiring` | Mapped |
| `com.seoulentertainment.app.ProviderType` | `com.lagradost.cloudstream3.ProviderType` | Mapped |
| `com.seoulentertainment.app.Score` | `com.lagradost.cloudstream3.Score` | Mapped |
| `com.seoulentertainment.app.SearchQuality` | `com.lagradost.cloudstream3.SearchQuality` | Mapped |
| `com.seoulentertainment.app.SearchResponse` | `com.lagradost.cloudstream3.SearchResponse` | Mapped |
| `com.seoulentertainment.app.SearchResponseList` | `com.lagradost.cloudstream3.SearchResponseList` | Mapped |
| `com.seoulentertainment.app.SeasonData` | `com.lagradost.cloudstream3.SeasonData` | Mapped |
| `com.seoulentertainment.app.ShowStatus` | `com.lagradost.cloudstream3.ShowStatus` | Mapped |
| `com.seoulentertainment.app.SubtitleFile` | `com.lagradost.cloudstream3.SubtitleFile` | Mapped |
| `com.seoulentertainment.app.TorrentLoadResponse` | `com.lagradost.cloudstream3.TorrentLoadResponse` | Mapped |
| `com.seoulentertainment.app.TorrentSearchResponse` | `com.lagradost.cloudstream3.TorrentSearchResponse` | Mapped |
| `com.seoulentertainment.app.TvSeriesLoadResponse` | `com.lagradost.cloudstream3.TvSeriesLoadResponse` | Mapped |
| `com.seoulentertainment.app.TvSeriesSearchResponse` | `com.lagradost.cloudstream3.TvSeriesSearchResponse` | Mapped |
| `com.seoulentertainment.app.TvType` | `com.lagradost.cloudstream3.TvType` | Mapped |
| `com.seoulentertainment.app.USER_AGENT` | `com.lagradost.cloudstream3.USER_AGENT` | Mapped |
| `com.seoulentertainment.app.VPNStatus` | `com.lagradost.cloudstream3.VPNStatus` | Mapped |
| `com.seoulentertainment.app.addDate` | `com.lagradost.cloudstream3.addDate` | Mapped |
| `com.seoulentertainment.app.addDub` | `com.lagradost.cloudstream3.addDub` | Mapped |
| `com.seoulentertainment.app.addDubStatus` | `com.lagradost.cloudstream3.addDubStatus` | Mapped |
| `com.seoulentertainment.app.addEpisodes` | `com.lagradost.cloudstream3.addEpisodes` | Mapped |
| `com.seoulentertainment.app.addPoster` | `com.lagradost.cloudstream3.addPoster` | Mapped |
| `com.seoulentertainment.app.addQuality` | `com.lagradost.cloudstream3.addQuality` | Mapped |
| `com.seoulentertainment.app.addSub` | `com.lagradost.cloudstream3.addSub` | Mapped |
| `com.seoulentertainment.app.amap` | `com.lagradost.cloudstream3.amap` | Mapped |
| `com.seoulentertainment.app.amapIndexed` | `com.lagradost.cloudstream3.amapIndexed` | Mapped |
| `com.seoulentertainment.app.apmap` | `com.lagradost.cloudstream3.apmap` | Mapped |
| `com.seoulentertainment.app.apmapIndexed` | `com.lagradost.cloudstream3.apmapIndexed` | Mapped |
| `com.seoulentertainment.app.app` | `com.lagradost.cloudstream3.app` | Mapped |
| `com.seoulentertainment.app.argamap` | `com.lagradost.cloudstream3.argamap` | Mapped |
| `com.seoulentertainment.app.base64Decode` | `com.lagradost.cloudstream3.base64Decode` | Mapped |
| `com.seoulentertainment.app.base64DecodeArray` | `com.lagradost.cloudstream3.base64DecodeArray` | Mapped |
| `com.seoulentertainment.app.base64Encode` | `com.lagradost.cloudstream3.base64Encode` | Mapped |
| `com.seoulentertainment.app.extractors.ByseSX` | `com.lagradost.cloudstream3.extractors.ByseSX` | Mapped |
| `com.seoulentertainment.app.extractors.Dailymotion` | `com.lagradost.cloudstream3.extractors.Dailymotion` | Mapped |
| `com.seoulentertainment.app.extractors.DoodLaExtractor` | `com.lagradost.cloudstream3.extractors.DoodLaExtractor` | Mapped |
| `com.seoulentertainment.app.extractors.DoodYtExtractor` | `com.lagradost.cloudstream3.extractors.DoodYtExtractor` | Mapped |
| `com.seoulentertainment.app.extractors.EmturbovidExtractor` | `com.lagradost.cloudstream3.extractors.EmturbovidExtractor` | Mapped |
| `com.seoulentertainment.app.extractors.FileMoon` | `com.lagradost.cloudstream3.extractors.FileMoon` | Mapped |
| `com.seoulentertainment.app.extractors.FilemoonV2` | `com.lagradost.cloudstream3.extractors.FilemoonV2` | Mapped |
| `com.seoulentertainment.app.extractors.Filesim` | `com.lagradost.cloudstream3.extractors.Filesim` | Mapped |
| `com.seoulentertainment.app.extractors.GDMirrorbot` | `com.lagradost.cloudstream3.extractors.GDMirrorbot` | Mapped |
| `com.seoulentertainment.app.extractors.Geodailymotion` | `com.lagradost.cloudstream3.extractors.Geodailymotion` | Mapped |
| `com.seoulentertainment.app.extractors.Gofile` | `com.lagradost.cloudstream3.extractors.Gofile` | Mapped |
| `com.seoulentertainment.app.extractors.Jeniusplay` | `com.lagradost.cloudstream3.extractors.Jeniusplay` | Mapped |
| `com.seoulentertainment.app.extractors.Krakenfiles` | `com.lagradost.cloudstream3.extractors.Krakenfiles` | Mapped |
| `com.seoulentertainment.app.extractors.LuluStream` | `com.lagradost.cloudstream3.extractors.LuluStream` | Mapped |
| `com.seoulentertainment.app.extractors.Mediafire` | `com.lagradost.cloudstream3.extractors.Mediafire` | Mapped |
| `com.seoulentertainment.app.extractors.MixDrop` | `com.lagradost.cloudstream3.extractors.MixDrop` | Mapped |
| `com.seoulentertainment.app.extractors.Mp4Upload` | `com.lagradost.cloudstream3.extractors.Mp4Upload` | Mapped |
| `com.seoulentertainment.app.extractors.OkRuHTTP` | `com.lagradost.cloudstream3.extractors.OkRuHTTP` | Mapped |
| `com.seoulentertainment.app.extractors.OkRuSSL` | `com.lagradost.cloudstream3.extractors.OkRuSSL` | Mapped |
| `com.seoulentertainment.app.extractors.PixelDrain` | `com.lagradost.cloudstream3.extractors.PixelDrain` | Mapped |
| `com.seoulentertainment.app.extractors.StreamSB` | `com.lagradost.cloudstream3.extractors.StreamSB` | Mapped |
| `com.seoulentertainment.app.extractors.StreamSB8` | `com.lagradost.cloudstream3.extractors.StreamSB8` | Mapped |
| `com.seoulentertainment.app.extractors.StreamTape` | `com.lagradost.cloudstream3.extractors.StreamTape` | Mapped |
| `com.seoulentertainment.app.extractors.StreamWishExtractor` | `com.lagradost.cloudstream3.extractors.StreamWishExtractor` | Mapped |
| `com.seoulentertainment.app.extractors.Streamlare` | `com.lagradost.cloudstream3.extractors.Streamlare` | Mapped |
| `com.seoulentertainment.app.extractors.Streamwish2` | `com.lagradost.cloudstream3.extractors.Streamwish2` | Mapped |
| `com.seoulentertainment.app.extractors.Upstream` | `com.lagradost.cloudstream3.extractors.Upstream` | Mapped |
| `com.seoulentertainment.app.extractors.VidHidePro` | `com.lagradost.cloudstream3.extractors.VidHidePro` | Mapped |
| `com.seoulentertainment.app.extractors.VidHidePro3` | `com.lagradost.cloudstream3.extractors.VidHidePro3` | Mapped |
| `com.seoulentertainment.app.extractors.VidHidePro5` | `com.lagradost.cloudstream3.extractors.VidHidePro5` | Mapped |
| `com.seoulentertainment.app.extractors.VidHidePro6` | `com.lagradost.cloudstream3.extractors.VidHidePro6` | Mapped |
| `com.seoulentertainment.app.extractors.VidStack` | `com.lagradost.cloudstream3.extractors.VidStack` | Mapped |
| `com.seoulentertainment.app.extractors.VidhideExtractor` | `com.lagradost.cloudstream3.extractors.VidhideExtractor` | Mapped |
| `com.seoulentertainment.app.extractors.Vidmoly` | `com.lagradost.cloudstream3.extractors.Vidmoly` | Mapped |
| `com.seoulentertainment.app.extractors.Vidmolyme` | `com.lagradost.cloudstream3.extractors.Vidmolyme` | Mapped |
| `com.seoulentertainment.app.extractors.Voe` | `com.lagradost.cloudstream3.extractors.Voe` | Mapped |
| `com.seoulentertainment.app.extractors.Vtbe` | `com.lagradost.cloudstream3.extractors.Vtbe` | Mapped |
| `com.seoulentertainment.app.extractors.XStreamCdn` | `com.lagradost.cloudstream3.extractors.XStreamCdn` | Mapped |
| `com.seoulentertainment.app.fixTitle` | `com.lagradost.cloudstream3.fixTitle` | Mapped |
| `com.seoulentertainment.app.fixUrl` | `com.lagradost.cloudstream3.fixUrl` | Mapped |
| `com.seoulentertainment.app.fixUrlNull` | `com.lagradost.cloudstream3.fixUrlNull` | Mapped |
| `com.seoulentertainment.app.getDurationFromString` | `com.lagradost.cloudstream3.getDurationFromString` | Mapped |
| `com.seoulentertainment.app.getQualityFromString` | `com.lagradost.cloudstream3.getQualityFromString` | Mapped |
| `com.seoulentertainment.app.imdbUrlToIdNullable` | `com.lagradost.cloudstream3.imdbUrlToIdNullable` | Mapped |
| `com.seoulentertainment.app.insecureApp` | `com.lagradost.cloudstream3.insecureApp` | Mapped |
| `com.seoulentertainment.app.mainPage` | `com.lagradost.cloudstream3.mainPage` | Mapped |
| `com.seoulentertainment.app.mainPageOf` | `com.lagradost.cloudstream3.mainPageOf` | Mapped |
| `com.seoulentertainment.app.mapper` | `com.lagradost.cloudstream3.mapper` | Mapped |
| `com.seoulentertainment.app.metaproviders.TmdbProvider` | `com.lagradost.cloudstream3.metaproviders.TmdbProvider` | Mapped |
| `com.seoulentertainment.app.metaproviders.TraktProvider` | `com.lagradost.cloudstream3.metaproviders.TraktProvider` | Mapped |
| `com.seoulentertainment.app.mvvm.Failure` | `com.lagradost.cloudstream3.mvvm.Failure` | Mapped |
| `com.seoulentertainment.app.mvvm.Loading` | `com.lagradost.cloudstream3.mvvm.Loading` | Mapped |
| `com.seoulentertainment.app.mvvm.Resource` | `com.lagradost.cloudstream3.mvvm.Resource` | Mapped |
| `com.seoulentertainment.app.mvvm.Success` | `com.lagradost.cloudstream3.mvvm.Success` | Mapped |
| `com.seoulentertainment.app.mvvm.logError` | `com.lagradost.cloudstream3.mvvm.logError` | Mapped |
| `com.seoulentertainment.app.mvvm.safe` | `com.lagradost.cloudstream3.mvvm.safe` | Mapped |
| `com.seoulentertainment.app.mvvm.safeApiCall` | `com.lagradost.cloudstream3.mvvm.safeApiCall` | Mapped |
| `com.seoulentertainment.app.mvvm.safeAsync` | `com.lagradost.cloudstream3.mvvm.safeAsync` | Mapped |
| `com.seoulentertainment.app.mvvm.safeFail` | `com.lagradost.cloudstream3.mvvm.safeFail` | Mapped |
| `com.seoulentertainment.app.mvvm.throwAbleToResource` | `com.lagradost.cloudstream3.mvvm.throwAbleToResource` | Mapped |
| `com.seoulentertainment.app.newAnimeLoadResponse` | `com.lagradost.cloudstream3.newAnimeLoadResponse` | Mapped |
| `com.seoulentertainment.app.newAnimeSearchResponse` | `com.lagradost.cloudstream3.newAnimeSearchResponse` | Mapped |
| `com.seoulentertainment.app.newAudioFile` | `com.lagradost.cloudstream3.newAudioFile` | Mapped |
| `com.seoulentertainment.app.newEpisode` | `com.lagradost.cloudstream3.newEpisode` | Mapped |
| `com.seoulentertainment.app.newHomePageResponse` | `com.lagradost.cloudstream3.newHomePageResponse` | Mapped |
| `com.seoulentertainment.app.newLiveSearchResponse` | `com.lagradost.cloudstream3.newLiveSearchResponse` | Mapped |
| `com.seoulentertainment.app.newLiveStreamLoadResponse` | `com.lagradost.cloudstream3.newLiveStreamLoadResponse` | Mapped |
| `com.seoulentertainment.app.newMovieLoadResponse` | `com.lagradost.cloudstream3.newMovieLoadResponse` | Mapped |
| `com.seoulentertainment.app.newMovieSearchResponse` | `com.lagradost.cloudstream3.newMovieSearchResponse` | Mapped |
| `com.seoulentertainment.app.newSearchResponseList` | `com.lagradost.cloudstream3.newSearchResponseList` | Mapped |
| `com.seoulentertainment.app.newSubtitleFile` | `com.lagradost.cloudstream3.newSubtitleFile` | Mapped |
| `com.seoulentertainment.app.newTorrentLoadResponse` | `com.lagradost.cloudstream3.newTorrentLoadResponse` | Mapped |
| `com.seoulentertainment.app.newTorrentSearchResponse` | `com.lagradost.cloudstream3.newTorrentSearchResponse` | Mapped |
| `com.seoulentertainment.app.newTvSeriesLoadResponse` | `com.lagradost.cloudstream3.newTvSeriesLoadResponse` | Mapped |
| `com.seoulentertainment.app.newTvSeriesSearchResponse` | `com.lagradost.cloudstream3.newTvSeriesSearchResponse` | Mapped |
| `com.seoulentertainment.app.plugins.BasePlugin` | `com.lagradost.cloudstream3.plugins.BasePlugin` | Mapped |
| `com.seoulentertainment.app.plugins.Plugin` | `com.lagradost.cloudstream3.plugins.Plugin` | Mapped |
| `com.seoulentertainment.app.plugins.REPOSITORIES_KEY` | `com.lagradost.cloudstream3.ui.settings.extensions.REPOSITORIES_KEY` | Mapped |
| `com.seoulentertainment.app.runAllAsync` | `com.lagradost.cloudstream3.runAllAsync` | Mapped |
| `com.seoulentertainment.app.syncproviders.SyncIdName` | `com.lagradost.cloudstream3.syncproviders.SyncIdName` | Mapped |
| `com.seoulentertainment.app.syncproviders.providers.Episode` | `com.lagradost.cloudstream3.Episode` | Mapped |
| `com.seoulentertainment.app.syncproviders.providers.SeasonData` | `com.lagradost.cloudstream3.SeasonData` | Mapped |
| `com.seoulentertainment.app.toNewSearchResponseList` | `com.lagradost.cloudstream3.toNewSearchResponseList` | Mapped |
| `com.seoulentertainment.app.ui.settings.getCurrentLocale` | `com.lagradost.cloudstream3.utils.getCurrentLocale` | Mapped |
| `com.seoulentertainment.app.utils.AppUtils` | `com.lagradost.cloudstream3.utils.AppUtils` | Mapped |
| `com.seoulentertainment.app.utils.CLEARKEY_UUID` | `com.lagradost.cloudstream3.utils.CLEARKEY_UUID` | Mapped |
| `com.seoulentertainment.app.utils.Coroutines` | `com.lagradost.cloudstream3.utils.Coroutines` | Mapped |
| `com.seoulentertainment.app.utils.DataStore` | `com.lagradost.cloudstream3.utils.DataStore` | Mapped |
| `com.seoulentertainment.app.utils.DataStoreHelper` | `com.lagradost.cloudstream3.utils.DataStoreHelper` | Mapped |
| `com.seoulentertainment.app.utils.DrmExtractorLink` | `com.lagradost.cloudstream3.utils.DrmExtractorLink` | Mapped |
| `com.seoulentertainment.app.utils.Event` | `com.lagradost.cloudstream3.utils.Event` | Mapped |
| `com.seoulentertainment.app.utils.ExtractorApi` | `com.lagradost.cloudstream3.utils.ExtractorApi` | Mapped |
| `com.seoulentertainment.app.utils.ExtractorLink` | `com.lagradost.cloudstream3.utils.ExtractorLink` | Mapped |
| `com.seoulentertainment.app.utils.ExtractorLinkType` | `com.lagradost.cloudstream3.utils.ExtractorLinkType` | Mapped |
| `com.seoulentertainment.app.utils.INFER_TYPE` | `com.lagradost.cloudstream3.utils.INFER_TYPE` | Mapped |
| `com.seoulentertainment.app.utils.PosDur` | `com.lagradost.cloudstream3.utils.PosDur` | Mapped |
| `com.seoulentertainment.app.utils.Qualities` | `com.lagradost.cloudstream3.utils.Qualities` | Mapped |
| `com.seoulentertainment.app.utils.ResumeWatchingResult` | `com.lagradost.cloudstream3.utils.ResumeWatchingResult` | Mapped |
| `com.seoulentertainment.app.utils.USER_PROVIDER_API` | `com.lagradost.cloudstream3.utils.USER_PROVIDER_API` | Mapped |
| `com.seoulentertainment.app.utils.fixUrl` | `com.lagradost.cloudstream3.fixUrl` | Mapped |
| `com.seoulentertainment.app.utils.getAndUnpack` | `com.lagradost.cloudstream3.utils.getAndUnpack` | Mapped |
| `com.seoulentertainment.app.utils.getCurrentLocale` | `com.lagradost.cloudstream3.utils.getCurrentLocale` | Mapped |
| `com.seoulentertainment.app.utils.getPacked` | `com.lagradost.cloudstream3.utils.getPacked` | Mapped |
| `com.seoulentertainment.app.utils.getQualityFromName` | `com.lagradost.cloudstream3.utils.getQualityFromName` | Mapped |
| `com.seoulentertainment.app.utils.httpsify` | `com.lagradost.cloudstream3.utils.httpsify` | Mapped |
| `com.seoulentertainment.app.utils.loadExtractor` | `com.lagradost.cloudstream3.utils.loadExtractor` | Mapped |
| `com.seoulentertainment.app.utils.newDrmExtractorLink` | `com.lagradost.cloudstream3.utils.newDrmExtractorLink` | Mapped |
| `com.seoulentertainment.app.utils.newExtractorLink` | `com.lagradost.cloudstream3.utils.newExtractorLink` | Mapped |
| `com.seoulentertainment.app.utils.videoskip.Episode` | `com.lagradost.cloudstream3.Episode` | Mapped |

---

## 2. Unmapped Base Classes (Filtered to exclude internal app/Instagram components)
**Count: 881**

These native base classes in `com.seoulentertainment.app` do not have a compatibility class in `com.lagradost.cloudstream3`. Internal UI/Instagram features, adapters, ViewModels, and services have been filtered out:

```kotlin
androidx.media3.extractor.mkv.MatroskaSeekMap
androidx.media3.extractor.mkv.UpdatedMatroskaExtractor
com.seoulentertainment.app.APIHolder
com.seoulentertainment.app.AcraApplication
com.seoulentertainment.app.AllLanguagesName
com.seoulentertainment.app.AniSearch
com.seoulentertainment.app.AutoDownloadMode
com.seoulentertainment.app.CoverImage
com.seoulentertainment.app.Data
com.seoulentertainment.app.ExceptionHandler
com.seoulentertainment.app.FocusDirection
com.seoulentertainment.app.FocusTarget
com.seoulentertainment.app.IDownloadableMinimum
com.seoulentertainment.app.Media
com.seoulentertainment.app.NonTintedDrawable
com.seoulentertainment.app.PROVIDER_STATUS_BETA_ONLY
com.seoulentertainment.app.PROVIDER_STATUS_DOWN
com.seoulentertainment.app.PROVIDER_STATUS_KEY
com.seoulentertainment.app.PROVIDER_STATUS_OK
com.seoulentertainment.app.PROVIDER_STATUS_SLOW
com.seoulentertainment.app.Page
com.seoulentertainment.app.PluginWindowManager
com.seoulentertainment.app.ProvidersInfoJson
com.seoulentertainment.app.SeoulEntertainmentApp
com.seoulentertainment.app.SeoulEntertainmentApplication
com.seoulentertainment.app.Title
com.seoulentertainment.app.Tracker
com.seoulentertainment.app.TrackerType
com.seoulentertainment.app.TrailerData
com.seoulentertainment.app.TvFocus
com.seoulentertainment.app.actions.AlwaysAskAction
com.seoulentertainment.app.actions.OpenInAppAction
com.seoulentertainment.app.actions.VideoClickAction
com.seoulentertainment.app.actions.VideoClickActionHolder
com.seoulentertainment.app.actions.makeTempM3U8Intent
com.seoulentertainment.app.actions.temp.Aria2Package
com.seoulentertainment.app.actions.temp.BiglyBTPackage
com.seoulentertainment.app.actions.temp.CopyClipboardAction
com.seoulentertainment.app.actions.temp.FludPackage
com.seoulentertainment.app.actions.temp.IDMPackage
com.seoulentertainment.app.actions.temp.IDMPlusPackage
com.seoulentertainment.app.actions.temp.JustPlayerPackage
com.seoulentertainment.app.actions.temp.LibreTorrentPackage
com.seoulentertainment.app.actions.temp.MinimalSubtitleLink
com.seoulentertainment.app.actions.temp.MinimalVideoLink
com.seoulentertainment.app.actions.temp.MpvExPackage
com.seoulentertainment.app.actions.temp.MpvKtPackage
com.seoulentertainment.app.actions.temp.MpvKtPreviewPackage
com.seoulentertainment.app.actions.temp.MpvPackage
com.seoulentertainment.app.actions.temp.MpvYTDLPackage
com.seoulentertainment.app.actions.temp.NextPlayerPackage
com.seoulentertainment.app.actions.temp.PlayInBrowserAction
com.seoulentertainment.app.actions.temp.PlayMirrorAction
com.seoulentertainment.app.actions.temp.SeoulEntertainmentPackage
com.seoulentertainment.app.actions.temp.ViewM3U8Action
com.seoulentertainment.app.actions.temp.VlcNightlyPackage
com.seoulentertainment.app.actions.temp.VlcPackage
com.seoulentertainment.app.actions.temp.WebVideoCastPackage
com.seoulentertainment.app.actions.temp.fcast.DefaultRegistrationListener
com.seoulentertainment.app.actions.temp.fcast.FcastAction
com.seoulentertainment.app.actions.temp.fcast.FcastManager
com.seoulentertainment.app.actions.temp.fcast.FcastSession
com.seoulentertainment.app.actions.temp.fcast.Opcode
com.seoulentertainment.app.actions.temp.fcast.PlayMessage
com.seoulentertainment.app.actions.temp.fcast.PlaybackErrorMessage
com.seoulentertainment.app.actions.temp.fcast.PlaybackUpdateMessage
com.seoulentertainment.app.actions.temp.fcast.PublicDeviceInfo
com.seoulentertainment.app.actions.temp.fcast.SeekMessage
com.seoulentertainment.app.actions.temp.fcast.SetSpeedMessage
com.seoulentertainment.app.actions.temp.fcast.SetVolumeMessage
com.seoulentertainment.app.actions.temp.fcast.VersionMessage
com.seoulentertainment.app.actions.temp.fcast.VolumeUpdateMessage
com.seoulentertainment.app.actions.updateDurationAndPosition
com.seoulentertainment.app.addSeasonNames
com.seoulentertainment.app.capitalizeString
com.seoulentertainment.app.capitalizeStringNullable
com.seoulentertainment.app.extractors.AccountData
com.seoulentertainment.app.extractors.AccountResponse
com.seoulentertainment.app.extractors.Acefile
com.seoulentertainment.app.extractors.AesHelper
com.seoulentertainment.app.extractors.Ahvsh
com.seoulentertainment.app.extractors.Aico
com.seoulentertainment.app.extractors.Asnwish
com.seoulentertainment.app.extractors.Auvexiug
com.seoulentertainment.app.extractors.Awish
com.seoulentertainment.app.extractors.BgwpCC
com.seoulentertainment.app.extractors.BigwarpArt
com.seoulentertainment.app.extractors.BigwarpIO
com.seoulentertainment.app.extractors.Blogger
com.seoulentertainment.app.extractors.ByseBuho
com.seoulentertainment.app.extractors.ByseQekaho
com.seoulentertainment.app.extractors.ByseVepoin
com.seoulentertainment.app.extractors.Bysezejataos
com.seoulentertainment.app.extractors.Cavanhabg
com.seoulentertainment.app.extractors.Cda
com.seoulentertainment.app.extractors.Cdnplayer
com.seoulentertainment.app.extractors.CdnwishCom
com.seoulentertainment.app.extractors.CineMMRedirect
com.seoulentertainment.app.extractors.CloudMailRu
com.seoulentertainment.app.extractors.ContentX
com.seoulentertainment.app.extractors.CsstOnline
com.seoulentertainment.app.extractors.D0000d
com.seoulentertainment.app.extractors.D000dCom
com.seoulentertainment.app.extractors.DBfilm
com.seoulentertainment.app.extractors.Data
com.seoulentertainment.app.extractors.DecryptKeys
com.seoulentertainment.app.extractors.DesuArcg
com.seoulentertainment.app.extractors.DesuDrive
com.seoulentertainment.app.extractors.DesuOdchan
com.seoulentertainment.app.extractors.DesuOdvip
com.seoulentertainment.app.extractors.DetailsRoot
com.seoulentertainment.app.extractors.Dhcplay
com.seoulentertainment.app.extractors.Dhtpre
com.seoulentertainment.app.extractors.Dokicloud
com.seoulentertainment.app.extractors.DoodCxExtractor
com.seoulentertainment.app.extractors.DoodLiExtractor
com.seoulentertainment.app.extractors.DoodPmExtractor
com.seoulentertainment.app.extractors.DoodShExtractor
com.seoulentertainment.app.extractors.DoodSoExtractor
com.seoulentertainment.app.extractors.DoodToExtractor
com.seoulentertainment.app.extractors.DoodWatchExtractor
com.seoulentertainment.app.extractors.DoodWfExtractor
com.seoulentertainment.app.extractors.DoodWsExtractor
com.seoulentertainment.app.extractors.Doodporn
com.seoulentertainment.app.extractors.Doodspro
com.seoulentertainment.app.extractors.DoodstreamCom
com.seoulentertainment.app.extractors.Dooood
com.seoulentertainment.app.extractors.Ds2play
com.seoulentertainment.app.extractors.Ds2video
com.seoulentertainment.app.extractors.DsstOnline
com.seoulentertainment.app.extractors.Dsvplay
com.seoulentertainment.app.extractors.Dumbalag
com.seoulentertainment.app.extractors.Dwish
com.seoulentertainment.app.extractors.Embedgram
com.seoulentertainment.app.extractors.Evoload
com.seoulentertainment.app.extractors.Evoload1
com.seoulentertainment.app.extractors.Ewish
com.seoulentertainment.app.extractors.FEmbed
com.seoulentertainment.app.extractors.FEnet
com.seoulentertainment.app.extractors.Fastream
com.seoulentertainment.app.extractors.FeHD
com.seoulentertainment.app.extractors.Fembed9hd
com.seoulentertainment.app.extractors.FileMoonIn
com.seoulentertainment.app.extractors.FileMoonSx
com.seoulentertainment.app.extractors.Filegram
com.seoulentertainment.app.extractors.FlaswishCom
com.seoulentertainment.app.extractors.FourCX
com.seoulentertainment.app.extractors.FourPichive
com.seoulentertainment.app.extractors.FourPlayRu
com.seoulentertainment.app.extractors.Fplayer
com.seoulentertainment.app.extractors.FsstOnline
com.seoulentertainment.app.extractors.GUpload
com.seoulentertainment.app.extractors.GamoVideo
com.seoulentertainment.app.extractors.Gdriveplayer
com.seoulentertainment.app.extractors.Gdriveplayerapi
com.seoulentertainment.app.extractors.Gdriveplayerapp
com.seoulentertainment.app.extractors.Gdriveplayerbiz
com.seoulentertainment.app.extractors.Gdriveplayerco
com.seoulentertainment.app.extractors.Gdriveplayerfun
com.seoulentertainment.app.extractors.Gdriveplayerio
com.seoulentertainment.app.extractors.Gdriveplayerme
com.seoulentertainment.app.extractors.Gdriveplayerorg
com.seoulentertainment.app.extractors.Gdriveplayerus
com.seoulentertainment.app.extractors.GenericM3U8
com.seoulentertainment.app.extractors.GofileData
com.seoulentertainment.app.extractors.GofileFile
com.seoulentertainment.app.extractors.GofileResponse
com.seoulentertainment.app.extractors.GoodstreamExtractor
com.seoulentertainment.app.extractors.Guccihide
com.seoulentertainment.app.extractors.Guxhag
com.seoulentertainment.app.extractors.HDMomPlayer
com.seoulentertainment.app.extractors.HDPlayerSystem
com.seoulentertainment.app.extractors.HDStreamAble
com.seoulentertainment.app.extractors.Habetar
com.seoulentertainment.app.extractors.Haxloppd
com.seoulentertainment.app.extractors.Hgcloudto
com.seoulentertainment.app.extractors.HglinkTo
com.seoulentertainment.app.extractors.HgplayCDN
com.seoulentertainment.app.extractors.HlsWish
com.seoulentertainment.app.extractors.Hotlinger
com.seoulentertainment.app.extractors.HubCloud
com.seoulentertainment.app.extractors.Hxfile
com.seoulentertainment.app.extractors.InternetArchive
com.seoulentertainment.app.extractors.ItemInfo
com.seoulentertainment.app.extractors.JWPlayer
com.seoulentertainment.app.extractors.Jodwish
com.seoulentertainment.app.extractors.JsonResponse
com.seoulentertainment.app.extractors.Keephealth
com.seoulentertainment.app.extractors.KotakAnimeid
com.seoulentertainment.app.extractors.Kotakajair
com.seoulentertainment.app.extractors.Kswplayer
com.seoulentertainment.app.extractors.LayarKaca
com.seoulentertainment.app.extractors.Linkbox
com.seoulentertainment.app.extractors.Lulustream1
com.seoulentertainment.app.extractors.Lulustream2
com.seoulentertainment.app.extractors.Luluvdoo
com.seoulentertainment.app.extractors.Luxubu
com.seoulentertainment.app.extractors.Lvturbo
com.seoulentertainment.app.extractors.M3u8Manifest
com.seoulentertainment.app.extractors.MailRu
com.seoulentertainment.app.extractors.MailRuData
com.seoulentertainment.app.extractors.MailRuVideoData
com.seoulentertainment.app.extractors.Main
com.seoulentertainment.app.extractors.Maxstream
com.seoulentertainment.app.extractors.Mdy
com.seoulentertainment.app.extractors.Megacloud
com.seoulentertainment.app.extractors.Meownime
com.seoulentertainment.app.extractors.MetaData
com.seoulentertainment.app.extractors.MetaGnathTuggers
com.seoulentertainment.app.extractors.MixDropAg
com.seoulentertainment.app.extractors.MixDropBz
com.seoulentertainment.app.extractors.MixDropCh
com.seoulentertainment.app.extractors.MixDropPs
com.seoulentertainment.app.extractors.MixDropSi
com.seoulentertainment.app.extractors.MixDropTo
com.seoulentertainment.app.extractors.Movhide
com.seoulentertainment.app.extractors.Moviehab
com.seoulentertainment.app.extractors.MoviehabNet
com.seoulentertainment.app.extractors.Moviesm4u
com.seoulentertainment.app.extractors.Multimovies
com.seoulentertainment.app.extractors.Multimoviesshg
com.seoulentertainment.app.extractors.Mvidoo
com.seoulentertainment.app.extractors.Mwish
com.seoulentertainment.app.extractors.MxDropTo
com.seoulentertainment.app.extractors.MyVidPlay
com.seoulentertainment.app.extractors.NathanFromSubject
com.seoulentertainment.app.extractors.Nekostream
com.seoulentertainment.app.extractors.Nekowish
com.seoulentertainment.app.extractors.Neonime7n
com.seoulentertainment.app.extractors.Neonime8n
com.seoulentertainment.app.extractors.Obeywish
com.seoulentertainment.app.extractors.Odnoklassniki
com.seoulentertainment.app.extractors.OkRuHTTPMobile
com.seoulentertainment.app.extractors.OkRuSSLMobile
com.seoulentertainment.app.extractors.OkRuVideo
com.seoulentertainment.app.extractors.PeaceMakerst
com.seoulentertainment.app.extractors.PeaceResponse
com.seoulentertainment.app.extractors.Peytonepre
com.seoulentertainment.app.extractors.Pichive
com.seoulentertainment.app.extractors.PixelDrainDev
com.seoulentertainment.app.extractors.PlayLtXyz
com.seoulentertainment.app.extractors.PlayRu
com.seoulentertainment.app.extractors.Playback
com.seoulentertainment.app.extractors.PlaybackDecrypt
com.seoulentertainment.app.extractors.PlaybackDecryptSource
com.seoulentertainment.app.extractors.PlaybackRoot
com.seoulentertainment.app.extractors.PlayerData
com.seoulentertainment.app.extractors.PlayerVoxzer
com.seoulentertainment.app.extractors.Playerwish
com.seoulentertainment.app.extractors.Playmogo
com.seoulentertainment.app.extractors.Quality
com.seoulentertainment.app.extractors.Rabbitstream
com.seoulentertainment.app.extractors.RapidVid
com.seoulentertainment.app.extractors.Rasacintaku
com.seoulentertainment.app.extractors.Resolutions
com.seoulentertainment.app.extractors.ResponseSource
com.seoulentertainment.app.extractors.Responses
com.seoulentertainment.app.extractors.Result
com.seoulentertainment.app.extractors.Ryderjet
com.seoulentertainment.app.extractors.SBPlay
com.seoulentertainment.app.extractors.SBfull
com.seoulentertainment.app.extractors.Sbasian
com.seoulentertainment.app.extractors.Sbface
com.seoulentertainment.app.extractors.Sbflix
com.seoulentertainment.app.extractors.Sblona
com.seoulentertainment.app.extractors.Sblongvu
com.seoulentertainment.app.extractors.Sbnet
com.seoulentertainment.app.extractors.Sbrapid
com.seoulentertainment.app.extractors.Sbsonic
com.seoulentertainment.app.extractors.Sbspeed
com.seoulentertainment.app.extractors.Sbthe
com.seoulentertainment.app.extractors.SecvideoOnline
com.seoulentertainment.app.extractors.Sendvid
com.seoulentertainment.app.extractors.Server1uns
com.seoulentertainment.app.extractors.SfastwishCom
com.seoulentertainment.app.extractors.ShaveTape
com.seoulentertainment.app.extractors.SibNet
com.seoulentertainment.app.extractors.Simpulumlamerop
com.seoulentertainment.app.extractors.Slmaxed
com.seoulentertainment.app.extractors.Smoothpre
com.seoulentertainment.app.extractors.Sobreatsesuyp
com.seoulentertainment.app.extractors.SobreatsesuypVideoData
com.seoulentertainment.app.extractors.Source
com.seoulentertainment.app.extractors.Sources
com.seoulentertainment.app.extractors.SourcesEncrypted
com.seoulentertainment.app.extractors.SourcesResponses
com.seoulentertainment.app.extractors.Ssbstream
com.seoulentertainment.app.extractors.StreamData
com.seoulentertainment.app.extractors.StreamEmbed
com.seoulentertainment.app.extractors.StreamHLS
com.seoulentertainment.app.extractors.StreamM4u
com.seoulentertainment.app.extractors.StreamSB1
com.seoulentertainment.app.extractors.StreamSB10
com.seoulentertainment.app.extractors.StreamSB11
com.seoulentertainment.app.extractors.StreamSB2
com.seoulentertainment.app.extractors.StreamSB3
com.seoulentertainment.app.extractors.StreamSB4
com.seoulentertainment.app.extractors.StreamSB5
com.seoulentertainment.app.extractors.StreamSB6
com.seoulentertainment.app.extractors.StreamSB7
com.seoulentertainment.app.extractors.StreamSB9
com.seoulentertainment.app.extractors.StreamSilk
com.seoulentertainment.app.extractors.StreamTapeNet
com.seoulentertainment.app.extractors.StreamTapeXyz
com.seoulentertainment.app.extractors.StreamhideCom
com.seoulentertainment.app.extractors.StreamhideTo
com.seoulentertainment.app.extractors.Streamhub
com.seoulentertainment.app.extractors.Streamhub2
com.seoulentertainment.app.extractors.Streamix
com.seoulentertainment.app.extractors.StreamoUpload
com.seoulentertainment.app.extractors.Streamplay
com.seoulentertainment.app.extractors.Streamsss
com.seoulentertainment.app.extractors.Streamup
com.seoulentertainment.app.extractors.Strwish
com.seoulentertainment.app.extractors.Strwish2
com.seoulentertainment.app.extractors.Subs
com.seoulentertainment.app.extractors.SubtitleData
com.seoulentertainment.app.extractors.SubtitlesWrapper
com.seoulentertainment.app.extractors.Supervideo
com.seoulentertainment.app.extractors.Swdyu
com.seoulentertainment.app.extractors.Swhoi
com.seoulentertainment.app.extractors.SystemResponse
com.seoulentertainment.app.extractors.TRsTX
com.seoulentertainment.app.extractors.Tantifilm
com.seoulentertainment.app.extractors.TantifilmData
com.seoulentertainment.app.extractors.TantifilmJsonData
com.seoulentertainment.app.extractors.TauVideo
com.seoulentertainment.app.extractors.TauVideoData
com.seoulentertainment.app.extractors.TauVideoUrls
com.seoulentertainment.app.extractors.Techinmind
com.seoulentertainment.app.extractors.Teve2ApiResponse
com.seoulentertainment.app.extractors.Teve2Link
com.seoulentertainment.app.extractors.Teve2Media
com.seoulentertainment.app.extractors.Track
com.seoulentertainment.app.extractors.Tracks
com.seoulentertainment.app.extractors.TrstxVideoData
com.seoulentertainment.app.extractors.Tubeless
com.seoulentertainment.app.extractors.Uasopt
com.seoulentertainment.app.extractors.Up4FunTop
com.seoulentertainment.app.extractors.Up4Stream
com.seoulentertainment.app.extractors.UpstreamExtractor
com.seoulentertainment.app.extractors.Uqload
com.seoulentertainment.app.extractors.Uqload1
com.seoulentertainment.app.extractors.Uqload2
com.seoulentertainment.app.extractors.Uqloadbz
com.seoulentertainment.app.extractors.Uqloadcx
com.seoulentertainment.app.extractors.UqloadsXyz
com.seoulentertainment.app.extractors.Urochsunloath
com.seoulentertainment.app.extractors.Userload
com.seoulentertainment.app.extractors.Userscloud
com.seoulentertainment.app.extractors.Uservideo
com.seoulentertainment.app.extractors.VSSource
com.seoulentertainment.app.extractors.VSTrack
com.seoulentertainment.app.extractors.Vicloud
com.seoulentertainment.app.extractors.VidHideHub
com.seoulentertainment.app.extractors.VidHidePro1
com.seoulentertainment.app.extractors.VidHidePro2
com.seoulentertainment.app.extractors.VidHidePro4
com.seoulentertainment.app.extractors.VidMoxy
com.seoulentertainment.app.extractors.VidNest
com.seoulentertainment.app.extractors.Vidara
com.seoulentertainment.app.extractors.Vide0Net
com.seoulentertainment.app.extractors.Videa
com.seoulentertainment.app.extractors.VideoPlayerData
com.seoulentertainment.app.extractors.VideoSeyred
com.seoulentertainment.app.extractors.VideoSeyredSource
com.seoulentertainment.app.extractors.VideoSource
com.seoulentertainment.app.extractors.Videzz
com.seoulentertainment.app.extractors.Vidgomunime
com.seoulentertainment.app.extractors.Vidgomunimesb
com.seoulentertainment.app.extractors.Vidmolybiz
com.seoulentertainment.app.extractors.Vidmolyto
com.seoulentertainment.app.extractors.Vido
com.seoulentertainment.app.extractors.Vidoza
com.seoulentertainment.app.extractors.Vidsonic
com.seoulentertainment.app.extractors.VinovoSi
com.seoulentertainment.app.extractors.VinovoTo
com.seoulentertainment.app.extractors.VkExtractor
com.seoulentertainment.app.extractors.Voe1
com.seoulentertainment.app.extractors.Voe2
com.seoulentertainment.app.extractors.WatchSB
com.seoulentertainment.app.extractors.Watchadsontape
com.seoulentertainment.app.extractors.Wibufile
com.seoulentertainment.app.extractors.WishembedPro
com.seoulentertainment.app.extractors.Wishfast
com.seoulentertainment.app.extractors.Wishonly
com.seoulentertainment.app.extractors.Xenolyzb
com.seoulentertainment.app.extractors.Yipsu
com.seoulentertainment.app.extractors.YourUpload
com.seoulentertainment.app.extractors.YoutubeMobileExtractor
com.seoulentertainment.app.extractors.YoutubeNoCookieExtractor
com.seoulentertainment.app.extractors.YoutubeShortLinkExtractor
com.seoulentertainment.app.extractors.Yufiles
com.seoulentertainment.app.extractors.Yuguaab
com.seoulentertainment.app.extractors.Zplayer
com.seoulentertainment.app.extractors.ZplayerV2
com.seoulentertainment.app.extractors.Ztreamhub
com.seoulentertainment.app.extractors.helper.AesHelper
com.seoulentertainment.app.extractors.helper.AsianEmbedHelper
com.seoulentertainment.app.extractors.helper.CryptoJS
com.seoulentertainment.app.extractors.helper.ExternalKeys
com.seoulentertainment.app.extractors.helper.GogoHelper
com.seoulentertainment.app.extractors.helper.GogoJsonData
com.seoulentertainment.app.extractors.helper.GogoSource
com.seoulentertainment.app.extractors.helper.GogoSources
com.seoulentertainment.app.extractors.helper.JwPlayerHelper
com.seoulentertainment.app.extractors.helper.NewExternalKeys
com.seoulentertainment.app.extractors.helper.NineAnimeHelper
com.seoulentertainment.app.extractors.helper.Track
com.seoulentertainment.app.extractors.helper.VstreamhubHelper
com.seoulentertainment.app.extractors.helper.WcoHelper
com.seoulentertainment.app.fetchUrls
com.seoulentertainment.app.getRhinoContext
com.seoulentertainment.app.imdbUrlToId
com.seoulentertainment.app.isAnimeBased
com.seoulentertainment.app.isAnimeOp
com.seoulentertainment.app.isAudioType
com.seoulentertainment.app.isEpisodeBased
com.seoulentertainment.app.isLiveStream
com.seoulentertainment.app.isMovieType
com.seoulentertainment.app.isUpcoming
com.seoulentertainment.app.json
com.seoulentertainment.app.metaproviders.Airs
com.seoulentertainment.app.metaproviders.Cast
com.seoulentertainment.app.metaproviders.Credits
com.seoulentertainment.app.metaproviders.Crew
com.seoulentertainment.app.metaproviders.CrossMetaData
com.seoulentertainment.app.metaproviders.CrossTmdbProvider
com.seoulentertainment.app.metaproviders.Data
com.seoulentertainment.app.metaproviders.Genre
com.seoulentertainment.app.metaproviders.Ids
com.seoulentertainment.app.metaproviders.Images
com.seoulentertainment.app.metaproviders.LinkData
com.seoulentertainment.app.metaproviders.Media
com.seoulentertainment.app.metaproviders.MediaDetails
com.seoulentertainment.app.metaproviders.MediaSummary
com.seoulentertainment.app.metaproviders.MyDramaListAPI
com.seoulentertainment.app.metaproviders.People
com.seoulentertainment.app.metaproviders.Person
com.seoulentertainment.app.metaproviders.Recommendations
com.seoulentertainment.app.metaproviders.SearchResult
com.seoulentertainment.app.metaproviders.Seasons
com.seoulentertainment.app.metaproviders.ShowEpisode
com.seoulentertainment.app.metaproviders.ShowEpisodes
com.seoulentertainment.app.metaproviders.ShowEpisodesItem
com.seoulentertainment.app.metaproviders.Source
com.seoulentertainment.app.metaproviders.SyncRedirector
com.seoulentertainment.app.metaproviders.Tag
com.seoulentertainment.app.metaproviders.TmdbLink
com.seoulentertainment.app.metaproviders.Trailer
com.seoulentertainment.app.metaproviders.TrailerDetails
com.seoulentertainment.app.metaproviders.TrailerNode
com.seoulentertainment.app.metaproviders.TrailerRoot
com.seoulentertainment.app.metaproviders.TraktEpisode
com.seoulentertainment.app.mvvm.DEBUG_EXCEPTION
com.seoulentertainment.app.mvvm.DEBUG_PRINT
com.seoulentertainment.app.mvvm.DebugException
com.seoulentertainment.app.mvvm.debugAssert
com.seoulentertainment.app.mvvm.debugException
com.seoulentertainment.app.mvvm.debugPrint
com.seoulentertainment.app.mvvm.debugWarning
com.seoulentertainment.app.mvvm.getAllMessages
com.seoulentertainment.app.mvvm.getStackTracePretty
com.seoulentertainment.app.mvvm.launchSafe
com.seoulentertainment.app.mvvm.normalSafeApiCall
com.seoulentertainment.app.mvvm.observe
com.seoulentertainment.app.mvvm.observeNullable
com.seoulentertainment.app.mvvm.suspendSafeApiCall
com.seoulentertainment.app.network.CloudflareKiller
com.seoulentertainment.app.network.DdosGuardKiller
com.seoulentertainment.app.network.DnsFallbackInterceptor
com.seoulentertainment.app.network.DynamicDomainRedirectInterceptor
com.seoulentertainment.app.network.Embed69CloudflareInterceptor
com.seoulentertainment.app.network.Embed69CookieSyncInterceptor
com.seoulentertainment.app.network.Http11ForcedInterceptor
com.seoulentertainment.app.network.IPv4OnlyDns
com.seoulentertainment.app.network.MirrorRedirectInterceptor
com.seoulentertainment.app.network.WebViewCookieJar
com.seoulentertainment.app.network.addAdGuardDns
com.seoulentertainment.app.network.addCanadianShieldDns
com.seoulentertainment.app.network.addCloudFlareDns
com.seoulentertainment.app.network.addDNSWatchDns
com.seoulentertainment.app.network.addDnsSbDns
com.seoulentertainment.app.network.addGenericDns
com.seoulentertainment.app.network.addGoogleDns
com.seoulentertainment.app.network.addQuad9Dns
com.seoulentertainment.app.network.buildDefaultClient
com.seoulentertainment.app.network.getHeaders
com.seoulentertainment.app.network.initClient
com.seoulentertainment.app.plugins.EXTENSIONS_CHANNEL_DESCRIPT
com.seoulentertainment.app.plugins.EXTENSIONS_CHANNEL_ID
com.seoulentertainment.app.plugins.EXTENSIONS_CHANNEL_NAME
com.seoulentertainment.app.plugins.Manifest
com.seoulentertainment.app.plugins.OnlinePluginData
com.seoulentertainment.app.plugins.PLUGINS_KEY
com.seoulentertainment.app.plugins.PLUGINS_KEY_LOCAL
com.seoulentertainment.app.plugins.PLUGIN_TAG
com.seoulentertainment.app.plugins.PLUGIN_VERSION_ALWAYS_UPDATE
com.seoulentertainment.app.plugins.PLUGIN_VERSION_NOT_SET
com.seoulentertainment.app.plugins.PREBUILT_PLUGIN_URLS
com.seoulentertainment.app.plugins.PluginClassLoader
com.seoulentertainment.app.plugins.PluginContextWrapper
com.seoulentertainment.app.plugins.PluginData
com.seoulentertainment.app.plugins.PluginManager
com.seoulentertainment.app.plugins.PluginWindowManager
com.seoulentertainment.app.plugins.SitePlugin
com.seoulentertainment.app.plugins.VotingApi
com.seoulentertainment.app.receivers.VideoDownloadRestartReceiver
com.seoulentertainment.app.sortUrls
com.seoulentertainment.app.subtitles.AbstractSubtitleEntities
com.seoulentertainment.app.subtitles.SingleSubtitleResource
com.seoulentertainment.app.subtitles.SubtitleEntity
com.seoulentertainment.app.subtitles.SubtitleResource
com.seoulentertainment.app.subtitles.SubtitleSearch
com.seoulentertainment.app.syncproviders.AbstractSyncStatus
com.seoulentertainment.app.syncproviders.AccountManager
com.seoulentertainment.app.syncproviders.BackupAPI
com.seoulentertainment.app.syncproviders.LibraryItem
com.seoulentertainment.app.syncproviders.LibraryList
com.seoulentertainment.app.syncproviders.LibraryMetadata
com.seoulentertainment.app.syncproviders.LoginInfo
com.seoulentertainment.app.syncproviders.Page
com.seoulentertainment.app.syncproviders.SavedResourceResponse
com.seoulentertainment.app.syncproviders.SavedSearchResponse
com.seoulentertainment.app.syncproviders.SubtitleAPI
com.seoulentertainment.app.syncproviders.SubtitleRepo
com.seoulentertainment.app.syncproviders.SyncAPI
com.seoulentertainment.app.syncproviders.SyncRepo
com.seoulentertainment.app.syncproviders.SyncResult
com.seoulentertainment.app.syncproviders.SyncSearchResult
com.seoulentertainment.app.syncproviders.SyncStatus
com.seoulentertainment.app.syncproviders.providers.Account
com.seoulentertainment.app.syncproviders.providers.ActivitiesResponse
com.seoulentertainment.app.syncproviders.providers.Addic7ed
com.seoulentertainment.app.syncproviders.providers.AllItemsResponse
com.seoulentertainment.app.syncproviders.providers.AlternativeTitles
com.seoulentertainment.app.syncproviders.providers.AniListApi
com.seoulentertainment.app.syncproviders.providers.AniListAvatar
com.seoulentertainment.app.syncproviders.providers.AniListData
com.seoulentertainment.app.syncproviders.providers.AniListFavoritesMediaConnection
com.seoulentertainment.app.syncproviders.providers.AniListFavourites
com.seoulentertainment.app.syncproviders.providers.AniListRoot
com.seoulentertainment.app.syncproviders.providers.AniListStatusType
com.seoulentertainment.app.syncproviders.providers.AniListTitleHolder
com.seoulentertainment.app.syncproviders.providers.AniListUser
com.seoulentertainment.app.syncproviders.providers.AniListViewer
com.seoulentertainment.app.syncproviders.providers.ApiKeyResponse
com.seoulentertainment.app.syncproviders.providers.ApiResponse
com.seoulentertainment.app.syncproviders.providers.ApiSearch
com.seoulentertainment.app.syncproviders.providers.Broadcast
com.seoulentertainment.app.syncproviders.providers.Builder
com.seoulentertainment.app.syncproviders.providers.CacheTimes
com.seoulentertainment.app.syncproviders.providers.Character
com.seoulentertainment.app.syncproviders.providers.CharacterConnection
com.seoulentertainment.app.syncproviders.providers.CharacterEdge
com.seoulentertainment.app.syncproviders.providers.CharacterImage
com.seoulentertainment.app.syncproviders.providers.CharacterName
com.seoulentertainment.app.syncproviders.providers.CompletedAt
com.seoulentertainment.app.syncproviders.providers.CoverImage
com.seoulentertainment.app.syncproviders.providers.Data
com.seoulentertainment.app.syncproviders.providers.Description
com.seoulentertainment.app.syncproviders.providers.Entries
com.seoulentertainment.app.syncproviders.providers.EpisodeMetadata
com.seoulentertainment.app.syncproviders.providers.Episodes
com.seoulentertainment.app.syncproviders.providers.Found
com.seoulentertainment.app.syncproviders.providers.FullAnilistList
com.seoulentertainment.app.syncproviders.providers.Genres
com.seoulentertainment.app.syncproviders.providers.GetDataData
com.seoulentertainment.app.syncproviders.providers.GetDataMedia
com.seoulentertainment.app.syncproviders.providers.GetDataMediaListEntry
com.seoulentertainment.app.syncproviders.providers.GetDataRoot
com.seoulentertainment.app.syncproviders.providers.GetSearchData
com.seoulentertainment.app.syncproviders.providers.GetSearchMedia
com.seoulentertainment.app.syncproviders.providers.GetSearchPage
com.seoulentertainment.app.syncproviders.providers.GetSearchRoot
com.seoulentertainment.app.syncproviders.providers.GetSearchTitle
com.seoulentertainment.app.syncproviders.providers.HistoryMediaObject
com.seoulentertainment.app.syncproviders.providers.Ids
com.seoulentertainment.app.syncproviders.providers.KITSU_MAX_SEARCH_LIMIT
com.seoulentertainment.app.syncproviders.providers.Kitsu
com.seoulentertainment.app.syncproviders.providers.KitsuAnimeAttributes
com.seoulentertainment.app.syncproviders.providers.KitsuAnimeData
com.seoulentertainment.app.syncproviders.providers.KitsuApi
com.seoulentertainment.app.syncproviders.providers.KitsuLinks
com.seoulentertainment.app.syncproviders.providers.KitsuNode
com.seoulentertainment.app.syncproviders.providers.KitsuNodeAttributes
com.seoulentertainment.app.syncproviders.providers.KitsuPosterImage
com.seoulentertainment.app.syncproviders.providers.KitsuRelationships
com.seoulentertainment.app.syncproviders.providers.KitsuRelationshipsAnime
com.seoulentertainment.app.syncproviders.providers.KitsuResponse
com.seoulentertainment.app.syncproviders.providers.KitsuStatusType
com.seoulentertainment.app.syncproviders.providers.KitsuTitles
com.seoulentertainment.app.syncproviders.providers.KitsuUserAvatar
com.seoulentertainment.app.syncproviders.providers.LikeAnime
com.seoulentertainment.app.syncproviders.providers.LikeData
com.seoulentertainment.app.syncproviders.providers.LikeFavourites
com.seoulentertainment.app.syncproviders.providers.LikeNode
com.seoulentertainment.app.syncproviders.providers.LikePageInfo
com.seoulentertainment.app.syncproviders.providers.LikeRoot
com.seoulentertainment.app.syncproviders.providers.LikeViewer
com.seoulentertainment.app.syncproviders.providers.ListStatus
com.seoulentertainment.app.syncproviders.providers.Lists
com.seoulentertainment.app.syncproviders.providers.LocalList
com.seoulentertainment.app.syncproviders.providers.LookupMapping
com.seoulentertainment.app.syncproviders.providers.MALApi
com.seoulentertainment.app.syncproviders.providers.MAL_MAX_SEARCH_LIMIT
com.seoulentertainment.app.syncproviders.providers.MainPicture
com.seoulentertainment.app.syncproviders.providers.MalAnime
com.seoulentertainment.app.syncproviders.providers.MalDatum
com.seoulentertainment.app.syncproviders.providers.MalList
com.seoulentertainment.app.syncproviders.providers.MalMainPicture
com.seoulentertainment.app.syncproviders.providers.MalNode
com.seoulentertainment.app.syncproviders.providers.MalRoot
com.seoulentertainment.app.syncproviders.providers.MalSearch
com.seoulentertainment.app.syncproviders.providers.MalSearchNode
com.seoulentertainment.app.syncproviders.providers.MalStatus
com.seoulentertainment.app.syncproviders.providers.MalStatusType
com.seoulentertainment.app.syncproviders.providers.MalTitleHolder
com.seoulentertainment.app.syncproviders.providers.MalUser
com.seoulentertainment.app.syncproviders.providers.Media
com.seoulentertainment.app.syncproviders.providers.MediaCoverImage
com.seoulentertainment.app.syncproviders.providers.MediaListCollection
com.seoulentertainment.app.syncproviders.providers.MediaListId
com.seoulentertainment.app.syncproviders.providers.MediaListItem
com.seoulentertainment.app.syncproviders.providers.MediaListItemRoot
com.seoulentertainment.app.syncproviders.providers.MediaObject
com.seoulentertainment.app.syncproviders.providers.MediaRecommendation
com.seoulentertainment.app.syncproviders.providers.MediaTitle
com.seoulentertainment.app.syncproviders.providers.MediaTrailer
com.seoulentertainment.app.syncproviders.providers.Metadata
com.seoulentertainment.app.syncproviders.providers.Movie
com.seoulentertainment.app.syncproviders.providers.MovieMetadata
com.seoulentertainment.app.syncproviders.providers.MyListStatus
com.seoulentertainment.app.syncproviders.providers.Node
com.seoulentertainment.app.syncproviders.providers.Nodes
com.seoulentertainment.app.syncproviders.providers.OpenSubtitlesApi
com.seoulentertainment.app.syncproviders.providers.Original
com.seoulentertainment.app.syncproviders.providers.Paging
com.seoulentertainment.app.syncproviders.providers.PayLoad
com.seoulentertainment.app.syncproviders.providers.PinExchangeResponse
com.seoulentertainment.app.syncproviders.providers.RatingMediaObject
com.seoulentertainment.app.syncproviders.providers.Recommendation
com.seoulentertainment.app.syncproviders.providers.RecommendationConnection
com.seoulentertainment.app.syncproviders.providers.RecommendationEdge
com.seoulentertainment.app.syncproviders.providers.Recommendations
com.seoulentertainment.app.syncproviders.providers.RelatedAnime
com.seoulentertainment.app.syncproviders.providers.ResponseToken
com.seoulentertainment.app.syncproviders.providers.Result
com.seoulentertainment.app.syncproviders.providers.ResultAttributes
com.seoulentertainment.app.syncproviders.providers.ResultData
com.seoulentertainment.app.syncproviders.providers.ResultDownloadLink
com.seoulentertainment.app.syncproviders.providers.ResultFeatureDetails
com.seoulentertainment.app.syncproviders.providers.ResultFiles
com.seoulentertainment.app.syncproviders.providers.Results
com.seoulentertainment.app.syncproviders.providers.Season
com.seoulentertainment.app.syncproviders.providers.SeasonEdge
com.seoulentertainment.app.syncproviders.providers.SeasonEdges
com.seoulentertainment.app.syncproviders.providers.SeasonMedia
com.seoulentertainment.app.syncproviders.providers.SeasonNextAiringEpisode
com.seoulentertainment.app.syncproviders.providers.SeasonNode
com.seoulentertainment.app.syncproviders.providers.SeasonResponse
com.seoulentertainment.app.syncproviders.providers.Show
com.seoulentertainment.app.syncproviders.providers.ShowMetadata
com.seoulentertainment.app.syncproviders.providers.SimklApi
com.seoulentertainment.app.syncproviders.providers.SimklEpisodeConstructor
com.seoulentertainment.app.syncproviders.providers.SimklListStatusType
com.seoulentertainment.app.syncproviders.providers.SimklScoreBuilder
com.seoulentertainment.app.syncproviders.providers.SimklSyncStatus
com.seoulentertainment.app.syncproviders.providers.SmallMalAnime
com.seoulentertainment.app.syncproviders.providers.Staff
com.seoulentertainment.app.syncproviders.providers.StaffImage
com.seoulentertainment.app.syncproviders.providers.StaffName
com.seoulentertainment.app.syncproviders.providers.StartSeason
com.seoulentertainment.app.syncproviders.providers.StartedAt
com.seoulentertainment.app.syncproviders.providers.Statistics
com.seoulentertainment.app.syncproviders.providers.Status
com.seoulentertainment.app.syncproviders.providers.StatusMediaObject
com.seoulentertainment.app.syncproviders.providers.StatusRequest
com.seoulentertainment.app.syncproviders.providers.Studios
com.seoulentertainment.app.syncproviders.providers.Sub
com.seoulentertainment.app.syncproviders.providers.SubData
com.seoulentertainment.app.syncproviders.providers.SubDlApi
com.seoulentertainment.app.syncproviders.providers.SubSourceApi
com.seoulentertainment.app.syncproviders.providers.SubTitleLink
com.seoulentertainment.app.syncproviders.providers.SubToken
com.seoulentertainment.app.syncproviders.providers.Subtitle
com.seoulentertainment.app.syncproviders.providers.Thumbnail
com.seoulentertainment.app.syncproviders.providers.Title
com.seoulentertainment.app.syncproviders.providers.Titles
com.seoulentertainment.app.syncproviders.providers.TokenRequest
com.seoulentertainment.app.syncproviders.providers.TokenResponse
com.seoulentertainment.app.syncproviders.providers.TrailerObject
com.seoulentertainment.app.syncproviders.providers.UpdatedAt
com.seoulentertainment.app.syncproviders.providers.Usage
com.seoulentertainment.app.syncproviders.providers.User
com.seoulentertainment.app.syncproviders.providers.UserData
com.seoulentertainment.app.toRatingInt
com.seoulentertainment.app.updateUrl
com.seoulentertainment.app.utils.Account
com.seoulentertainment.app.utils.Anilist
com.seoulentertainment.app.utils.AppContextUtils
com.seoulentertainment.app.utils.AppDebug
com.seoulentertainment.app.utils.AtomicList
com.seoulentertainment.app.utils.AtomicMutableList
com.seoulentertainment.app.utils.BackPressedCallbackHelper
com.seoulentertainment.app.utils.BackupFile
com.seoulentertainment.app.utils.BackupUtils
com.seoulentertainment.app.utils.BackupVars
com.seoulentertainment.app.utils.BatteryOptimizationChecker
com.seoulentertainment.app.utils.BiometricCallback
com.seoulentertainment.app.utils.Bitmap
com.seoulentertainment.app.utils.BookmarkedData
com.seoulentertainment.app.utils.C
com.seoulentertainment.app.utils.CLEARKEY_DRM_UUID
com.seoulentertainment.app.utils.CallbackHelper
com.seoulentertainment.app.utils.CastHelper
com.seoulentertainment.app.utils.CastOptionsProvider
com.seoulentertainment.app.utils.CombinedMedia
com.seoulentertainment.app.utils.ConsistentLiveData
com.seoulentertainment.app.utils.DOWNLOAD_EPISODE_CACHE
com.seoulentertainment.app.utils.DOWNLOAD_EPISODE_CACHE_BACKUP
com.seoulentertainment.app.utils.DOWNLOAD_HEADER_CACHE
com.seoulentertainment.app.utils.DOWNLOAD_HEADER_CACHE_BACKUP
com.seoulentertainment.app.utils.Drawable
com.seoulentertainment.app.utils.DrmInitData
com.seoulentertainment.app.utils.DynamicString
com.seoulentertainment.app.utils.Editor
com.seoulentertainment.app.utils.EmptyEvent
com.seoulentertainment.app.utils.ExtractorLinkPlayList
com.seoulentertainment.app.utils.FavoritesData
com.seoulentertainment.app.utils.FillerEpisodeCheck
com.seoulentertainment.app.utils.Format
com.seoulentertainment.app.utils.GitInfo
com.seoulentertainment.app.utils.HlsMultivariantPlaylist
com.seoulentertainment.app.utils.HlsPlaylistParser
com.seoulentertainment.app.utils.IDisposable
com.seoulentertainment.app.utils.IDisposableHelper
com.seoulentertainment.app.utils.Image
com.seoulentertainment.app.utils.ImageLoader
com.seoulentertainment.app.utils.InAppUpdater
com.seoulentertainment.app.utils.JsHunter
com.seoulentertainment.app.utils.JsUnpacker
com.seoulentertainment.app.utils.KEY_RESULT_SORT
com.seoulentertainment.app.utils.Language639
com.seoulentertainment.app.utils.LanguageMetadata
com.seoulentertainment.app.utils.LazyHlsDownloadData
com.seoulentertainment.app.utils.Levenshtein
com.seoulentertainment.app.utils.LibrarySearchResponse
com.seoulentertainment.app.utils.LogLevel
com.seoulentertainment.app.utils.Logger
com.seoulentertainment.app.utils.M3u8Helper
com.seoulentertainment.app.utils.M3u8Helper2
com.seoulentertainment.app.utils.M3u8Stream
com.seoulentertainment.app.utils.Mal
com.seoulentertainment.app.utils.MalSyncPage
com.seoulentertainment.app.utils.MappingRoot
com.seoulentertainment.app.utils.Message
com.seoulentertainment.app.utils.MimeTypes
com.seoulentertainment.app.utils.Mp4Box
com.seoulentertainment.app.utils.Mp4aObjectType
com.seoulentertainment.app.utils.PLAYREADY_DRM_UUID
com.seoulentertainment.app.utils.PLAYREADY_UUID
com.seoulentertainment.app.utils.PROGRAM_ID_LIST_KEY
com.seoulentertainment.app.utils.ParserException
com.seoulentertainment.app.utils.PercentageCropImageView
com.seoulentertainment.app.utils.PlayListItem
com.seoulentertainment.app.utils.ProviderPage
com.seoulentertainment.app.utils.PsshAtomUtil
com.seoulentertainment.app.utils.RESULT_DUB
com.seoulentertainment.app.utils.RESULT_EPISODE
com.seoulentertainment.app.utils.RESULT_FAVORITES_STATE_DATA
com.seoulentertainment.app.utils.RESULT_RESUME_WATCHING
com.seoulentertainment.app.utils.RESULT_RESUME_WATCHING_HAS_MIGRATED
com.seoulentertainment.app.utils.RESULT_RESUME_WATCHING_OLD
com.seoulentertainment.app.utils.RESULT_SEASON
com.seoulentertainment.app.utils.RESULT_SUBSCRIBED_STATE_DATA
com.seoulentertainment.app.utils.RESULT_WATCH_STATE
com.seoulentertainment.app.utils.RESULT_WATCH_STATE_DATA
com.seoulentertainment.app.utils.Rendition
com.seoulentertainment.app.utils.ResourceLiveData
com.seoulentertainment.app.utils.SchemeData
com.seoulentertainment.app.utils.Season
com.seoulentertainment.app.utils.ShortLink
com.seoulentertainment.app.utils.ShortUrl
com.seoulentertainment.app.utils.Show
com.seoulentertainment.app.utils.SingleSelectionHelper
com.seoulentertainment.app.utils.SnackbarHelper
com.seoulentertainment.app.utils.StringResource
com.seoulentertainment.app.utils.StringUtils
com.seoulentertainment.app.utils.SubscribedData
com.seoulentertainment.app.utils.SubtitleHelper
com.seoulentertainment.app.utils.SubtitleUtils
com.seoulentertainment.app.utils.SyncPage
com.seoulentertainment.app.utils.SyncPages
com.seoulentertainment.app.utils.SyncUtil
com.seoulentertainment.app.utils.TestResult
com.seoulentertainment.app.utils.TestResultList
com.seoulentertainment.app.utils.TestResultLoad
com.seoulentertainment.app.utils.TestResultProvider
com.seoulentertainment.app.utils.TestingUtils
com.seoulentertainment.app.utils.TsLink
com.seoulentertainment.app.utils.TvChannelUtils
com.seoulentertainment.app.utils.USER_PINNED_PROVIDERS
com.seoulentertainment.app.utils.USER_SELECTED_HOMEPAGE_API
com.seoulentertainment.app.utils.UriUtil
com.seoulentertainment.app.utils.Util
com.seoulentertainment.app.utils.VIDEO_PLAYER_BRIGHTNESS
com.seoulentertainment.app.utils.VIDEO_POS_DUR
com.seoulentertainment.app.utils.VIDEO_WATCH_STATE
com.seoulentertainment.app.utils.Variant
com.seoulentertainment.app.utils.VariantInfo
com.seoulentertainment.app.utils.Vector2
com.seoulentertainment.app.utils.WIDEVINE_DRM_UUID
com.seoulentertainment.app.utils.WIDEVINE_UUID
com.seoulentertainment.app.utils.drawableToBitmap
com.seoulentertainment.app.utils.extractorApis
com.seoulentertainment.app.utils.getExtractorApiFromName
com.seoulentertainment.app.utils.getImageFromDrawable
com.seoulentertainment.app.utils.getPostForm
com.seoulentertainment.app.utils.getSafeParcelableExtra
com.seoulentertainment.app.utils.premium.BookmarkSyncManager
com.seoulentertainment.app.utils.premium.DashboardResult
com.seoulentertainment.app.utils.premium.DownloadCheckResult
com.seoulentertainment.app.utils.premium.DownloadValidateResponse
com.seoulentertainment.app.utils.premium.FeedCacheManager
com.seoulentertainment.app.utils.premium.FirebaseManager
com.seoulentertainment.app.utils.premium.HlsClipper
com.seoulentertainment.app.utils.premium.HlsSegment
com.seoulentertainment.app.utils.premium.LiveEmojiAnimator
com.seoulentertainment.app.utils.premium.PlayCheckResult
com.seoulentertainment.app.utils.premium.PremiumManager
com.seoulentertainment.app.utils.premium.ProfileBadgeOption
com.seoulentertainment.app.utils.premium.ProfileCacheData
com.seoulentertainment.app.utils.premium.ProfileEmojiOption
com.seoulentertainment.app.utils.premium.ProfileNotCreatedException
com.seoulentertainment.app.utils.premium.ProfileOptionsResponse
com.seoulentertainment.app.utils.premium.SyncRecord
com.seoulentertainment.app.utils.premium.UnlockHistoryItem
com.seoulentertainment.app.utils.premium.UnlockHistoryResponse
com.seoulentertainment.app.utils.premium.UnlockResponse
com.seoulentertainment.app.utils.premium.UserRole
com.seoulentertainment.app.utils.premium.VersionCheckResponse
com.seoulentertainment.app.utils.premium.VersionDeprecatedException
com.seoulentertainment.app.utils.premium.WatchHistorySyncManager
com.seoulentertainment.app.utils.registerBroadcastReceiver
com.seoulentertainment.app.utils.requireReferer
com.seoulentertainment.app.utils.schemaStripRegex
com.seoulentertainment.app.utils.serializers.NonEmptySerializer
com.seoulentertainment.app.utils.serializers.UriSerializer
com.seoulentertainment.app.utils.serializers.WriteOnlySerializer
com.seoulentertainment.app.utils.setText
com.seoulentertainment.app.utils.setTextHtml
com.seoulentertainment.app.utils.toUs
com.seoulentertainment.app.utils.txt
com.seoulentertainment.app.utils.unshortenLinkSafe
com.seoulentertainment.app.utils.videoskip.Account
com.seoulentertainment.app.utils.videoskip.AniSkip
com.seoulentertainment.app.utils.videoskip.AniSkipInterval
com.seoulentertainment.app.utils.videoskip.AniSkipResponse
com.seoulentertainment.app.utils.videoskip.AnimeSkip
com.seoulentertainment.app.utils.videoskip.ApiData
com.seoulentertainment.app.utils.videoskip.ApiRoot
com.seoulentertainment.app.utils.videoskip.Data
com.seoulentertainment.app.utils.videoskip.IntroDbResponse
com.seoulentertainment.app.utils.videoskip.IntroDbSkip
com.seoulentertainment.app.utils.videoskip.Login
com.seoulentertainment.app.utils.videoskip.LoginData
com.seoulentertainment.app.utils.videoskip.LoginRoot
com.seoulentertainment.app.utils.videoskip.MyApiClient
com.seoulentertainment.app.utils.videoskip.Payload
com.seoulentertainment.app.utils.videoskip.Root
com.seoulentertainment.app.utils.videoskip.SearchShow
com.seoulentertainment.app.utils.videoskip.Segment
com.seoulentertainment.app.utils.videoskip.SkipAPI
com.seoulentertainment.app.utils.videoskip.SkipStamp
com.seoulentertainment.app.utils.videoskip.SkipType
com.seoulentertainment.app.utils.videoskip.Stamp
com.seoulentertainment.app.utils.videoskip.TheIntroDBSkip
com.seoulentertainment.app.utils.videoskip.Timestamp
com.seoulentertainment.app.utils.videoskip.Type
com.seoulentertainment.app.utils.videoskip.VideoSkipStamp
```

---

## 3. Compatibility Imports Needed by Extensions
**Count: 43**

These are imports used by extensions (targeting `com.lagradost.cloudstream3`) that are **not yet defined/mapped** in our compatibility layer. 

### Case A: Exists in Base App (Unmapped in Compat Layer)
These classes or symbols exist in our base app `com.seoulentertainment.app` but do not have compatibility shims mapped yet. **To fix these, create a mapping in the compatibility layer to forward calls to the matching base class.**

| Extension Expected Import (lagradost) | Matching Base App Class (seoulentertainment) | Status |
| :--- | :--- | :--- |
| `com.lagradost.cloudstream3.APIHolder.capitalize` | `com.seoulentertainment.app.APIHolder` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.APIHolder.getCaptchaToken` | `com.seoulentertainment.app.APIHolder` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.APIHolder.unixTime` | `com.seoulentertainment.app.APIHolder` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.APIHolder.unixTimeMS` | `com.seoulentertainment.app.APIHolder` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.extractors.helper.AesHelper.cryptoAESHandler` | `com.seoulentertainment.app.extractors.VidStack` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.metaproviders.TmdbLink` | `com.seoulentertainment.app.metaproviders.TmdbLink` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.network.` | `com.seoulentertainment.app.network.Http11ForcedInterceptor` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.network.CloudflareKiller` | `com.seoulentertainment.app.network.CloudflareKiller` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.network.WebViewResolver` | `com.seoulentertainment.app.network.Http11ForcedInterceptor` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.plugins.CloudstreamPlugin` | `com.seoulentertainment.app.plugins.PluginManager` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.plugins.PluginData` | `com.seoulentertainment.app.plugins.PluginData` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.plugins.PluginManager` | `com.seoulentertainment.app.plugins.PluginManager` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.plugins.RepositoryManager` | `com.seoulentertainment.app.plugins.RepositoryManager` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.plugins.SitePlugin` | `com.seoulentertainment.app.plugins.SitePlugin` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.syncproviders.AccountManager` | `com.seoulentertainment.app.syncproviders.AccountManager` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.syncproviders.AccountManager.Companion.malApi` | `com.seoulentertainment.app.syncproviders.providers.Node` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.syncproviders.SyncRepo` | `com.seoulentertainment.app.syncproviders.SyncRepo` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.syncproviders.providers.AniListApi` | `com.seoulentertainment.app.syncproviders.providers.AniListApi` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.syncproviders.providers.AniListApi.CoverImage` | `com.seoulentertainment.app.syncproviders.providers.Node` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.syncproviders.providers.AniListApi.LikePageInfo` | `com.seoulentertainment.app.syncproviders.providers.Node` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.syncproviders.providers.AniListApi.Media` | `com.seoulentertainment.app.syncproviders.providers.Node` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.syncproviders.providers.AniListApi.RecommendationConnection` | `com.seoulentertainment.app.syncproviders.providers.Node` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.syncproviders.providers.AniListApi.SeasonNextAiringEpisode` | `com.seoulentertainment.app.syncproviders.providers.Node` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.syncproviders.providers.AniListApi.Title` | `com.seoulentertainment.app.syncproviders.providers.Node` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.syncproviders.providers.MALApi.MalAnime` | `com.seoulentertainment.app.syncproviders.providers.Node` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.syncproviders.providers.MALApi.Recommendations` | `com.seoulentertainment.app.syncproviders.providers.Node` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.syncproviders.providers.SimklApi.Companion.MediaObject` | `com.seoulentertainment.app.syncproviders.providers.Node` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.syncproviders.providers.SimklApi.Companion.getPosterUrl` | `com.seoulentertainment.app.syncproviders.providers.Node` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.ui.home.HomeViewModel.Companion.getResumeWatching` | `com.seoulentertainment.app.ui.setup.SetupFragmentMedia` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.ui.settings.Globals.TV` | `com.seoulentertainment.app.ui.setup.SetupFragmentMedia` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.ui.settings.Globals.isLayout` | `com.seoulentertainment.app.ui.setup.SetupFragmentMedia` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.ui.settings.extensions.RepositoryData` | `com.seoulentertainment.app.ui.setup.SetupFragmentMedia` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.utils.` | `com.seoulentertainment.app.utils.AppDebug` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.utils.AppContextUtils.html` | `com.seoulentertainment.app.utils.AppDebug` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.utils.AppContextUtils.setDefaultFocus` | `com.seoulentertainment.app.utils.AppDebug` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.utils.JsUnpacker` | `com.seoulentertainment.app.utils.JsUnpacker` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.utils.M3u8Helper` | `com.seoulentertainment.app.utils.M3u8Helper` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.utils.M3u8Helper.Companion.generateM3u8` | `com.seoulentertainment.app.utils.AppDebug` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.utils.StringUtils.encodeUri` | `com.seoulentertainment.app.utils.AppDebug` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.utils.SubtitleHelper` | `com.seoulentertainment.app.utils.SubtitleHelper` | Unmapped (Needs Bridge) |
| `com.lagradost.cloudstream3.utils.UIHelper.colorFromAttribute` | `com.seoulentertainment.app.utils.AppDebug` | Unmapped (Needs Bridge) |

### Case B: Completely Missing (Does not exist in either layer)
These classes or methods do not exist anywhere in the `seoulentertainment` base app or the compatibility layer. They have been deprecated or deleted from both. **To fix these, either re-introduce their definitions or implement stub definitions in the compatibility layer to prevent runtime crashes.**

```kotlinsh
com.lagradost.cloudstream3.
com.lagradost.cloudstream3.R
```
