package com.google.android.material.color;

import android.content.Context;
import android.content.res.loader.ResourcesLoader;
import android.os.Build;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import java.util.Map;

/**
 * Opens Material's own runtime color table to YoloLook. It lives in this package because
 * {@link ColorResourcesLoaderCreator} is package-private, and the public API always adds its own color overlay on top.
 */
@RequiresApi(Build.VERSION_CODES.R)
public final class YoloPaletteLoader
{
  private YoloPaletteLoader() {}

  /** @param colors color resource id -> ARGB value */
  @Nullable
  public static ResourcesLoader create(@NonNull Context context, @NonNull Map<Integer, Integer> colors)
  {
    return ColorResourcesLoaderCreator.create(context, colors);
  }
}
