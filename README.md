# Nugies SMP Tweaks

Extra origins and tweaks for Nugies SMP. Fabric, Minecraft 1.21.1, requires Origins 1.13.

## Origins

Sleeping Beauty, Warden, Whale, Jellyfish, Moobloom, Frog, Copper Golem, Snow Golem, Happy Ghastling, Breezeborn, Nether Piggy, Withered Skeleton, Firefly.

## Layout

All paths are under `src/`.

| Path | Contents |
|---|---|
| `main/resources/data/nugies_smp_tweaks/origins` | One file per origin |
| `main/resources/data/nugies_smp_tweaks/powers/<origin>` | That origin's powers |
| `main/resources/data/nugies_smp_tweaks/powers/general` | Powers shared by several origins |
| `main/kotlin/com/macuguita/power` | Custom power types used by more than one origin |
| `main/kotlin/com/macuguita/<feature>` | Code for one feature (echolocation, firefly, jellyfish, whale) |

To add an origin, also list it in `main/resources/data/origins/origin_layers/origin.json`.

## Credits

Firefly Poop texture adapted from "Unused Textures" by Malcolm Riley
(https://github.com/malcolmriley/unused-textures), CC BY 4.0 (https://creativecommons.org/licenses/by/4.0/).

## License

EUPL-1.2, see [LICENSE](LICENSE).
