package org.sebsy.cicd;

import java.util.Comparator;
import java.util.Objects;

/**
 * A semantic version, as the course defines it: MAJOR.MINOR.PATCH.
 *
 * <p>This is the class the labs grow. It has no dependency and no I/O, so a unit test runs in
 * milliseconds and a coverage threshold means something.
 */
public record Version(int major, int minor, int patch) implements Comparable<Version> {

  /** Number by number, never as text: 1.10.0 comes after 1.9.0. */
  private static final Comparator<Version> ORDER =
      Comparator.comparingInt(Version::major)
          .thenComparingInt(Version::minor)
          .thenComparingInt(Version::patch);

  public Version {
    if (major < 0 || minor < 0 || patch < 0) {
      throw new IllegalArgumentException(
          "a version number is never negative: " + format(major, minor, patch));
    }
  }

  /** Parses {@code 1.4.2}. Anything else is rejected rather than guessed. */
  public static Version parse(String raw) {
    Objects.requireNonNull(raw, "raw");
    String[] parts = raw.strip().split("\\.");
    if (parts.length != 3) {
      throw malformed(raw, null);
    }
    try {
      return new Version(
          Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
    } catch (NumberFormatException e) {
      throw malformed(raw, e);
    }
  }

  /** A fix: only the patch moves. */
  public Version nextPatch() {
    return new Version(major, minor, patch + 1);
  }

  /** A feature: the minor moves and the patch goes back to zero. */
  public Version nextMinor() {
    return new Version(major, minor + 1, 0);
  }

  /** A breaking change: the major moves, minor and patch go back to zero. */
  public Version nextMajor() {
    return new Version(major + 1, 0, 0);
  }

  /** TP 08 step 12: deliberate defect for SpotBugs, a String compared with ==. */
  static boolean sameText(String a, String b) {
    return a == b;
  }

  @Override
  public int compareTo(Version other) {
    return ORDER.compare(this, other);
  }

  @Override
  public String toString() {
    return format(major, minor, patch);
  }

  private static String format(int major, int minor, int patch) {
    return major + "." + minor + "." + patch;
  }

  private static IllegalArgumentException malformed(String raw, Throwable cause) {
    return new IllegalArgumentException("expected MAJOR.MINOR.PATCH, got: " + raw, cause);
  }
}
