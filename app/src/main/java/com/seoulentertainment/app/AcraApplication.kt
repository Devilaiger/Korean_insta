package com.seoulentertainment.app

/**
 * Deprecated alias for SeoulEntertainmentApp for backwards compatibility with plugins.
 * Use SeoulEntertainmentApp instead.
 */
@Deprecated(
    message = "AcraApplication is deprecated, use SeoulEntertainmentApp instead",
    replaceWith = ReplaceWith("com.seoulentertainment.app.SeoulEntertainmentApp"),
    level = DeprecationLevel.WARNING
)
class AcraApplication {
	companion object {

		@Deprecated(
		    message = "AcraApplication is deprecated, use SeoulEntertainmentApp instead",
		    replaceWith = ReplaceWith("com.seoulentertainment.app.SeoulEntertainmentApp.context"),
		    level = DeprecationLevel.WARNING
		)
		val context get() = SeoulEntertainmentApp.context

		@Deprecated(
		    message = "AcraApplication is deprecated, use SeoulEntertainmentApp instead",
		    replaceWith = ReplaceWith("com.seoulentertainment.app.SeoulEntertainmentApp.removeKeys(folder)"),
		    level = DeprecationLevel.WARNING
		)
		fun removeKeys(folder: String): Int? =
		    SeoulEntertainmentApp.removeKeys(folder)

		@Deprecated(
		    message = "AcraApplication is deprecated, use SeoulEntertainmentApp instead",
		    replaceWith = ReplaceWith("com.seoulentertainment.app.SeoulEntertainmentApp.setKey(path, value)"),
		    level = DeprecationLevel.WARNING
		)
		fun <T> setKey(path: String, value: T) =
			SeoulEntertainmentApp.setKey(path, value)

		@Deprecated(
		    message = "AcraApplication is deprecated, use SeoulEntertainmentApp instead",
		    replaceWith = ReplaceWith("com.seoulentertainment.app.SeoulEntertainmentApp.setKey(folder, path, value)"),
		    level = DeprecationLevel.WARNING
		)
		fun <T> setKey(folder: String, path: String, value: T) =
			SeoulEntertainmentApp.setKey(folder, path, value)

		@Deprecated(
		    message = "AcraApplication is deprecated, use SeoulEntertainmentApp instead",
		    replaceWith = ReplaceWith("com.seoulentertainment.app.SeoulEntertainmentApp.getKey(path, defVal)"),
		    level = DeprecationLevel.WARNING
		)
		inline fun <reified T : Any> getKey(path: String, defVal: T?): T? =
			SeoulEntertainmentApp.getKey(path, defVal)

		@Deprecated(
		    message = "AcraApplication is deprecated, use SeoulEntertainmentApp instead",
		    replaceWith = ReplaceWith("com.seoulentertainment.app.SeoulEntertainmentApp.getKey(path)"),
		    level = DeprecationLevel.WARNING
		)
		inline fun <reified T : Any> getKey(path: String): T? =
			SeoulEntertainmentApp.getKey(path)

		@Deprecated(
		    message = "AcraApplication is deprecated, use SeoulEntertainmentApp instead",
		    replaceWith = ReplaceWith("com.seoulentertainment.app.SeoulEntertainmentApp.getKey(folder, path)"),
		    level = DeprecationLevel.WARNING
		)
		inline fun <reified T : Any> getKey(folder: String, path: String): T? =
		    SeoulEntertainmentApp.getKey(folder, path)

		@Deprecated(
		    message = "AcraApplication is deprecated, use SeoulEntertainmentApp instead",
		    replaceWith = ReplaceWith("com.seoulentertainment.app.SeoulEntertainmentApp.getKey(folder, path, defVal)"),
		    level = DeprecationLevel.WARNING
		)
		inline fun <reified T : Any> getKey(folder: String, path: String, defVal: T?): T? =
			SeoulEntertainmentApp.getKey(folder, path, defVal)
	}
}
