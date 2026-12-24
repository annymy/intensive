# Хазова Анна
Для четвертого домашнего задания приложение было переписано.
- В приложение была добавлена поддержка `Spring Boot`. Он создает `SessionFactory` и `EntityManagerFactory` автоматически.
- Параметры подключения к БД описаны в файле `application.properties`.
Таким образом приложение у нас теперь поддерживает `Jackson`, `Tomcat`, `SpringMVC` и `Hibernate`.
- В приложении больше нет DAO-слоя. `Spring data JPA` сам генерирует все CRUD-операции через `UserService` + `UserRepository`
- Взаимодействие с пользователем теперь идет через HTTP, а не консоль(`Postman`).
- Транзакциями сейчас управляет `Spring` в `@Transactional`.
- Написаны тесты с использованием `Mockito` и `MockMVC`.