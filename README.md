# Ev Beyin

```mermaid
classDiagram
    Animal <|-- Dog
    Animal <|-- Cat

    User "1" --> "*" Post : creates
    Post "1" *-- "*" Comment : contains

    User ..> AuthService : uses
    Repository ..|> IRepository : implements
```
