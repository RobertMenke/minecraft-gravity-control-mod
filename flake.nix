{
  description = "Random Gravity — a Fabric mod for Minecraft 1.21.10 that randomizes gravity direction for all players";

  inputs = {
    nixpkgs.url = "github:NixOS/nixpkgs/nixos-unstable";
    flake-utils.url = "github:numtide/flake-utils";
  };

  outputs = { self, nixpkgs, flake-utils }:
    flake-utils.lib.eachDefaultSystem (system:
      let
        pkgs = import nixpkgs { inherit system; };
        # Minecraft 1.21.10, Fabric Loom 1.17 and Gradle 9.6.1 all run on JDK 21.
        jdk = pkgs.jdk21;
      in
      {
        devShells.default = pkgs.mkShell {
          packages = [
            jdk
            pkgs.git
          ];

          # Gradle itself is provided by the project's wrapper (./gradlew, pinned to
          # 9.6.1), so the dev shell only needs a matching JDK on the PATH.
          JAVA_HOME = "${jdk}";

          shellHook = ''
            export JAVA_HOME="${jdk}"
            echo "Random Gravity dev shell"
            echo "  $(${jdk}/bin/java -version 2>&1 | head -n 1)"
            echo "  Build with:  ./gradlew build"
          '';
        };
      });
}
