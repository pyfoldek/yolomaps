package app.organicmaps.sdk.util;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import java.net.InetSocketAddress;
import java.net.Proxy;

/**
 * The single switch for everything the app sends to the network: all requests, native ones included,
 * go through {@link HttpClient}, which asks this class first.
 */
public final class NetworkGuard
{
  private static volatile boolean sOffline;
  @Nullable
  private static volatile Proxy sProxy;

  private NetworkGuard() {}

  public static void setOffline(boolean offline)
  {
    sOffline = offline;
  }

  /** @param proxy SOCKS proxy for all requests, or null for a direct connection. */
  public static void setProxy(@Nullable Proxy proxy)
  {
    sProxy = proxy;
  }

  public static boolean isOffline()
  {
    return sOffline;
  }

  @Nullable
  public static Proxy getProxy()
  {
    return sProxy;
  }

  /** WebView does not go through HttpClient, so it may load nothing unless the connection is direct. */
  public static boolean isDirect()
  {
    return !sOffline && sProxy == null;
  }

  /**
   * Parses "host:port".
   * The address stays unresolved: this runs on the main thread, where lookups are forbidden.
   * @return null if the address is not valid.
   */
  @Nullable
  public static Proxy parseSocks(@NonNull String address)
  {
    final String trimmed = address.trim();
    final int colon = trimmed.lastIndexOf(':');
    if (colon <= 0)
      return null;
    try
    {
      final int port = Integer.parseInt(trimmed.substring(colon + 1));
      if (port < 1 || port > 65535)
        return null;
      return new Proxy(Proxy.Type.SOCKS, InetSocketAddress.createUnresolved(trimmed.substring(0, colon), port));
    }
    catch (NumberFormatException e)
    {
      return null;
    }
  }
}
