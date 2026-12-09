package org.sebsy.cicd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Arrange / Act / Assert, one behaviour per test — the shape the labs extend. */
class VersionTest {

  @Test
  @DisplayName("parse reads MAJOR.MINOR.PATCH")
  void parse_reads_the_three_numbers() {
    Version version = Version.parse("1.4.2");

    assertEquals(1, version.major());
    assertEquals(4, version.minor());
    assertEquals(2, version.patch());
  }

  @Test
  @DisplayName("a fix only moves the patch")
  void next_patch_only_moves_the_patch() {
    Version next = Version.parse("1.4.2").nextPatch();

    assertEquals("1.4.3", next.toString());
  }

  @Test
  @DisplayName("a feature resets the patch")
  void next_minor_resets_the_patch() {
    Version next = Version.parse("1.4.2").nextMinor();

    assertEquals("1.5.0", next.toString());
  }

  @Test
  @DisplayName("a major resets the patch and minor")
  void next_major_resets_minor_and_patch() {
    Version next = Version.parse("1.4.2").nextMajor();

    assertEquals("2.0.0", next.toString());
  }

  @Test
  @DisplayName("versions compare number by number, not as text")
  void compare_is_numeric() {
    assertTrue(Version.parse("1.10.0").compareTo(Version.parse("1.9.0")) > 0);
  }

  @Test
  @DisplayName("the major decides first, whatever the minor and patch")
  void compare_checks_major_before_minor_and_patch() {
    assertTrue(Version.parse("2.0.0").compareTo(Version.parse("1.99.99")) > 0);
  }

  @Test
  @DisplayName("a malformed version is rejected, never guessed")
  void parse_rejects_garbage() {
    assertThrows(IllegalArgumentException.class, () -> Version.parse("1.4"));
  }

  @Test
  @DisplayName("three parts that are not all numbers are rejected")
  void parse_rejects_non_numeric_parts() {
    assertThrows(IllegalArgumentException.class, () -> Version.parse("1.4.x"));
  }

  @Test
  @DisplayName("0.0.0 is a valid version: SemVer only forbids negative numbers")
  void parse_accepts_0_0_0() {
    Version version = Version.parse("0.0.0");

    assertEquals("0.0.0", version.toString());
  }

  @Test
  @DisplayName("a fake wrong verification")
  void compare_string_with_foublr_equals() {
    String test = "test";

    assertTrue(test == "test");
  }
}
