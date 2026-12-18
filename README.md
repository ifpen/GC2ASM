# GC2ASM

[![Maven Central Version][maven-central-badge]][maven-central]
[![License CeCILL 2.1][license-badge]][cecill-2.1]

A Java converter from GC proprietary data to Allotrope's ASM data.

A project from [IFP Energies Nouvelles][ifpen], a public research, innovation and
training organization in the fields of energy, transport and the environment.

> [!IMPORTANT]
> Some values in a converted ASM Document are placeholders, or are missing, because ChemStation does not record them.
> Read [Output caveats](docs/output-caveats.md) before trusting converted values.

## Usage

Pass a ChemStation run folder and a `.ch` file as the two arguments. For folder conversion, channel filenames (such as `FID1A.ch`) are resolved from the detector and signal names in `Result.xml`.

ChemStation injection timestamps are interpreted as UTC by default. If the instrument records local times, pass its time zone to `withZoneId`, as shown below.

```java
import fr.ifpen.allotropeconverters.allotrope_models.gc.GasChromatographySimpleModel;
import fr.ifpen.allotropeconverters.gc.AllotropeConversionTools;
import fr.ifpen.allotropeconverters.gc.chemstation.ChemStationToAllotropeMapperBuilder;
import jakarta.xml.bind.JAXBException;

import java.io.IOException;
import java.nio.file.Path;
import java.time.ZoneId;

public class Example {
    public static void main(String[] args) throws IOException, JAXBException {
        Path folderPath = Path.of(args[0]);
        Path filePath = Path.of(args[1]);
        AllotropeConversionTools converter = new AllotropeConversionTools();

        GasChromatographySimpleModel fromFolder = converter.convertFolderToAllotrope(folderPath);
        GasChromatographySimpleModel fromFile = converter.convertChFileToAllotrope(filePath);
        System.out.println(AllotropeConversionTools.schema(fromFolder).toPrettyString());
        System.out.println(AllotropeConversionTools.schema(fromFile).toPrettyString());

        AllotropeConversionTools localTimeConverter = new AllotropeConversionTools(
                new ChemStationToAllotropeMapperBuilder()
                        .withZoneId(ZoneId.of("Europe/Paris"))
                        .build());
        System.out.println(localTimeConverter.convertFolderToAllotropeTree(folderPath).toPrettyString());
    }
}
```

## Development

The project only needs JDK 17 and Maven: use whatever local setup you prefer.

### Docker Sandbox (optional)

If you want to work with an AI coding agent in an isolated environment, the repository
includes a [Docker Sandboxes][docker-sandboxes] environment (`sbxenv.yaml`). It runs
Claude Code with the published mise kit, which installs the JDK and Maven versions pinned in
`.mise.toml`, and a small network-policy kit (`.sandbox/mise-network`) that only allows
the hosts needed to download that toolchain and Maven dependencies.

Install Docker Sandboxes ([platform requirements][docker-sandboxes-install]), then sign in:

```shell
winget install Docker.sbx   # Windows; see the installation guide for macOS and Linux
sbx login
```

From the repository root, review and start the environment:

```shell
sbx env plan
sbx env run
```

Inside the sandbox, install the pinned toolchain once, then build as usual:

```shell
mise install
mvn package
```

## Supported files

- Chemstation V179
- Chemstation V181

## Roadmap

Support for Thermo's Chromeleon data.

## License

The code is available under the [CeCILL 2.1][cecill-2.1] license, 
which is compatible with GNU GPL, GNU Affero GPL and EUPL.  
The [ASM JSON schemas][asm] are available under [CC-BY-NC 4.0][cc-by-nc-4.0] terms.

[//]: # (@formatter:off)

[maven-central-badge]: https://img.shields.io/maven-central/v/fr.ifpen.allotropeconverters/gc2asm
[license-badge]: https://img.shields.io/badge/License-CeCILL_2.1-green

[maven-central]: https://central.sonatype.com/artifact/fr.ifpen.allotropeconverters/gc2asm
[cecill-2.1]: https://opensource.org/license/cecill-2-1
[ifpen]: https://www.ifpenergiesnouvelles.com/
[asm]: https://www.allotrope.org/asm
[cc-by-nc-4.0]: https://creativecommons.org/licenses/by-nc/4.0/
[docker-sandboxes]: https://docs.docker.com/ai/sandboxes/
[docker-sandboxes-install]: https://docs.docker.com/ai/sandboxes/install/
