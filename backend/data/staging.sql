update "projects" as "p"
set
    "type" = 'individual',
    "state" = 'active',
    "adminUiBaseUrl" = 'https://staging.bayern.ehrenamtskarte.app',
    "adminTimeZoneDefault" = 'Europe/Berlin',
    "appDownloadLink" = 'https://staging.bayern.ehrenamtskarte.app/download',
    -- primaryLight: #8377A9, primaryDark: #8377A9 (signed ARGB ints)
    "appTheme" = '{"type": "AppTheme00", "primaryLightColor": -8161367, "primaryDarkColor": -8161367}'::jsonb,
    "appMapConfig" = '{"type": "MapConfig00", "initialFocus": {"latitude": 48.949444, "longitude": 11.395}, "initialZoomLevel": 6.0}'::jsonb,
    "sharedProjectIconSet" = '{"lightScalable": "assets/bayern/icon.png", "darkScalable": "assets/bayern/icon.png"}'::jsonb,
    -- categories: [0, 1, 2, 3, 4, 5, 6, 7, 8, 9]
    "sharedStoreCategories" = '["vehicles", "multimedia", "health_sports_wellness", "education_culture_entertainment", "services_finances", "fashion_beauty", "living_home_garden", "leisure_travel_accommodation", "food_drinks_gastronomy", "other"]'::jsonb
where
    "p"."label" = 'bayern.ehrenamtskarte.app';

update "projects" as "p"
set
    "type" = 'individual',
    "state" = 'active',
    "adminUiBaseUrl" = 'https://staging.koblenz.sozialpass.app',
    "adminTimeZoneDefault" = 'Europe/Berlin',
    "appDownloadLink" = 'https://staging.koblenz.sozialpass.app/download',
    -- primaryLight: #D10074, primaryDark: #FF68BC (signed ARGB ints)
    "appTheme" = '{"type": "AppTheme00", "primaryLightColor": -3080076, "primaryDarkColor": -38724}'::jsonb,
    "appMapConfig" = '{"type": "MapConfig00", "initialFocus": {"latitude": 50.3575886, "longitude": 7.5846829}, "initialZoomLevel": 10.0}'::jsonb,
    "sharedProjectIconSet" = '{"lightScalable": "assets/koblenz/icon.png", "darkScalable": "assets/koblenz/icon.png"}'::jsonb,
    -- categories: [9, 10, 11, 12, 13, 14, 15, 16, 17, 18]
    "sharedStoreCategories" = '["other", "lunch_tables", "clothing_second_hand", "culture_museums_leisure", "education", "cinemas_theaters_concerts", "pharmacies_health", "digital_participation", "sports_exercise_dance", "mobility"]'::jsonb
where
    "p"."label" = 'koblenz.sozialpass.app';

update "projects" as "p"
set
    "type" = 'individual',
    "state" = 'active',
    "adminUiBaseUrl" = 'https://staging.nuernberg.sozialpass.app',
    "adminTimeZoneDefault" = 'Europe/Berlin',
    "appDownloadLink" = 'https://staging.nuernberg.sozialpass.app/download',
    -- primaryLight: #D88C51, primaryDark: #F9B787 (signed ARGB ints)
    "appTheme" = '{"type": "AppTheme00", "primaryLightColor": -2585519, "primaryDarkColor": -411769}'::jsonb,
    "appMapConfig" = '{"type": "MapConfig00", "initialFocus": {"latitude": 49.460983, "longitude": 11.061859}, "initialZoomLevel": 10.0}'::jsonb,
    "sharedProjectIconSet" = '{"lightScalable": "assets/nuernberg/body-logo.png", "darkScalable": "assets/nuernberg/body-logo.png"}'::jsonb,
    -- categories: [9, 10, 11, 12, 13, 14, 15, 16, 17, 18]
    "sharedStoreCategories" = '["other", "lunch_tables", "clothing_second_hand", "culture_museums_leisure", "education", "cinemas_theaters_concerts", "pharmacies_health", "digital_participation", "sports_exercise_dance", "mobility"]'::jsonb
where
    "p"."label" = 'nuernberg.sozialpass.app';
