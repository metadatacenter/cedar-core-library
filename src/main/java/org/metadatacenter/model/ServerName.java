package org.metadatacenter.model;

import org.jspecify.annotations.Nullable;

public enum ServerName {

  GROUP("group", "CEDAR Group Server"),
  MESSAGING("messaging", "CEDAR Messaging Server"),
  REPO("repo", "CEDAR Repo Server"),
  RESOURCE("resource", "CEDAR Resource Server"),
  ARTIFACT("artifact", "CEDAR Template Server"),
  TERMINOLOGY("terminology", "CEDAR Terminology Server"),
  USER("user", "CEDAR User Server"),
  WORKER("worker", "CEDAR Worker Server"),
  OPENVIEW("openview", "CEDAR OpenView Server"),
  MONITOR("monitor", "CEDAR Monitor Server"),
  BRIDGE("bridge", "CEDAR Bridge Server");

  private final String name;

  /**
   * What this server calls itself on its index page.
   *
   * <p>Not derived from the name: the display forms capitalise differently (OpenView) and the
   * artifact server has reported itself as "CEDAR Template Server" since before it was renamed. Each
   * string is what that server's index page has always returned, kept here so the identical
   * IndexResource subclasses that carried them could go.
   */
  private final String displayName;

  ServerName(String name, String displayName) {
    this.name = name;
    this.displayName = displayName;
  }

  public String getDisplayName() {
    return displayName;
  }

  public static @Nullable ServerName forName(String server) {
    for (ServerName s : ServerName.values()) {
      if (s.getName().equals(server)) {
        return s;
      }
    }
    return null;
  }

  public String getName() {
    return name;
  }
}
