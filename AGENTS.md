## Style

Follow Java's naming and coding style.

Use google-java-format as formatter, run format **every time** before commit.


## Coding Structure and Organization

Prioritize **Modularize** and **Decoupling**. 

Plan module structure and dependencies in advance, and every module should have minimal dependencies.

**Logic should not be implemented twice**. If so, extract them into abstract layer or common utilities. 


## Git

Always commit after code changes, unless user request not to do so.

Do **atomic** commits, only one feature can be commited at a time.

Use *Conventional Commits* for commit messages, i.e. `feat: xxx`, `fix: xxx`, `refactor: xxx`.


## Versioning

Do **SemVer** versioning. Only version when git workspace is clean, and use git tags to record the version.

Before publishing/advancing a new version, ask user's approval.
