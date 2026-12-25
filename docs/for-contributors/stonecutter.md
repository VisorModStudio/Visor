Stonecutter is a great tool to manage multi-version project in a single branch.

But, it requires different approach to developing such projects.

Visor contributors must follow these rules and tips, to not mess up the codebase:

# Rules
## General
1. Before contributing, run compile on all versions, to ensure you didn't break other versions.

The rule may be ignored if you made changes that are not affected by mc versions. E.g. API or a class rename. But only when changes are minimal. 
When many classes are affected, it is better to compile all to be sure.

2. Make commits only from the latest version Visor supports.

If you switch to older version and commit, uncommented and commented stonecutter
blocks will be seen as "changes", messing up commits history.

3. Minimize the amount of stonecutter code by using cross-version abstractions.

Stonecutter code is harder to read and understand, therefore we need to minimize its usage,
hide in abstractions.

There are adapters, facades, bridges and replicas providing stability of logic in all versions Visor supports.
For more info check api/compatibility/multiversion.
Later, it will be migrated to separate project - MultiversionLib.

4. Refactor with "Search in comments and strings"

Code for other Minecraft versions is commented out.
To not risk breaking other versions, always select "Search in comments and strings" option in your IDE when refactoring

## Mixins

# Tips

## General
1. Do not use "Optimize imports" feature in IDE

"Optimize imports" may remove stonecutter comments breaking multi-versioning