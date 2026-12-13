# Menu row artwork

The [WebP resources](src/main/res/drawable-nodpi) use the `menu_app_` prefix. Glass Tiles, Rounded Cards, Floating Dock, and Minimal Icons fit the transparent marks inside their existing surfaces. Tizen Squircle and Fire TV Tiles place the marks over app-specific gradients and a shared texture.

## Brand mark sources

| Resource | Source |
| --- | --- |
| `menu_app_youtube` | [YouTube full-color icon](https://commons.wikimedia.org/wiki/File:YouTube_full-color_icon_(2024).svg) |
| `menu_app_youtube_music` | [YouTube Music icon](https://commons.wikimedia.org/wiki/File:YouTube_Music_icon_2024.svg) |
| `menu_app_smarttube` | [SmartTube project icon](https://github.com/yuliskov/SmartTube/blob/124e7a90cb46ca4d1c00db560d5a7381156d292e/images/app_icon.png), trimmed and exported as WebP under the [MIT License](src/main/assets/licenses/smarttube.txt) |
| `menu_app_netflix` | [Netflix N symbol](https://commons.wikimedia.org/wiki/File:Netflix_2016_N_logo.svg) |
| `menu_app_spotify` | [Spotify symbol](https://commons.wikimedia.org/wiki/File:2024_Spotify_logo_without_text.svg) |
| `menu_app_prime_video` | [Prime Video wordmark](https://commons.wikimedia.org/wiki/File:Prime_Video_logo_(2024).svg), rendered in lighter blue |
| `menu_app_disney_plus` | [Disney+ wordmark](https://commons.wikimedia.org/wiki/File:Disney%2B_2024.svg), rendered in white |
| `menu_app_hbo_max` | [HBO Max wordmark](https://commons.wikimedia.org/wiki/File:HBO_Max_(2025).svg), rendered in white |
| `menu_app_vidio` | [Vidio wordmark](https://commons.wikimedia.org/wiki/File:Vidio_logo.svg) |
| `menu_app_vision_plus` | [Vision+ wordmark](https://commons.wikimedia.org/wiki/File:Logo_Vision%2B.svg) |
| `menu_app_iqiyi` | [iQIYI wordmark](https://www.iq.com/?lang=en_us) |

`menu_app_squircle_texture` was created with the built-in ImageGen tool using this prompt.

> Use case: ui-mockup. Asset type: a single reusable monochrome texture image for full-bleed Android TV app tiles. Square overhead digital material, charcoal-black tinted frosted glass with a very soft broad light fading diagonally from top left across the middle, gently falling off to a dark graphite bottom. Extremely restrained large-scale studio lighting, subtly visible fine micrograin, no recognizable forms, ample quiet center for an application logo to be overlaid at runtime. The full square canvas is only the texture, edge to edge. Pure grayscale with deep blacks and mid-gray top-left, zero white hotspots. No actual logo, no text, no lines, no sparkles, no bezel, no rounded corners, no drop shadow, no framing, no card outline, no borders or margins. It must read as one elegant quiet material when viewed at 108dp.
