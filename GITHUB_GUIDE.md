# Как загрузить RESCUE HUB на GitHub

Задание требует не просто загрузку ZIP: минимум 4 Issues, 2 feature-ветки, 6 осмысленных коммитов и 2 Pull Request. Ниже предложен план публикации готового исходного кода по функциональным частям. Это не подмена истории первоначальной разработки; в PR честно укажите, что проверяете и интегрируете подготовленные модули.

## 1. Подготовка

Установите Git (https://git-scm.com/downloads), войдите на https://github.com. В IDEA откройте Terminal в корне `RESCUE-HUB` (там, где pom.xml). Команды ниже подходят для Git Bash / терминала IDEA. Выполняйте их по порядку, не делайте `git add .` в начале.

```bash
git --version
git config --global user.name "Ваше имя"
git config --global user.email "Ваш email GitHub"
git init -b main
git add pom.xml .gitignore README.md
git commit -m "Initialize Maven project and documentation"
```

На GitHub нажмите New repository. Название `rescue-hub`, Public или Private (при Private предоставьте преподавателю доступ). Не добавляйте README, .gitignore или license при создании, так как они уже локально. Скопируйте HTTPS URL репозитория. Подставьте свой логин:

```bash
git remote add origin https://github.com/ВАШ_ЛОГИН/rescue-hub.git
git push -u origin main
```

Если Git требует входа, авторизуйтесь через браузер / Git Credential Manager, либо через IDEA → Settings → Version Control → GitHub. Не публикуйте токены в файлах.

## 2. Четыре Issues

На GitHub откройте Issues → New issue и создайте четыре задачи (номера могут отличаться):

1. «Модели и база SQLite» — создать таблицы, ограничения и 30 учебных записей.
2. «Алгоритм совпадений и транзакции» — проверить баллы, статусы, rollback.
3. «Интерфейс Swing и MVC» — сводка, каталог, форма, сравнение и история.
4. «Тестирование и документация» — JUnit, ручные сценарии, README и инструкции.

## 3. Первая feature-ветка: база и логика

```bash
git switch -c feature/database-and-matching
git add src/main/java/rescuehub/model src/main/resources
git commit -m "Add report models and SQLite schema with demo data"
git add src/main/java/rescuehub/repository
git commit -m "Implement JDBC repositories and prepared queries"
git add src/main/java/rescuehub/service
git commit -m "Implement matching rules and transactional decisions"
git push -u origin feature/database-and-matching
```

На GitHub выберите Compare & pull request. Base: main; compare: feature/database-and-matching. Название: «SQLite и сервис совпадений». В описании укажите изменения, фактически выполненные проверки, ссылки на Issues 1 и 2 (`Closes #1`, `Closes #2`, если номера совпадают). После проверки Files changed нажмите Merge pull request → Create a merge commit → Confirm merge. Не выбирайте squash, если хотите сохранить отдельные коммиты. Не удаляйте ветку до сдачи.

## 4. Вторая feature-ветка: интерфейс и тесты

Вернитесь в терминал. Неотслеживаемые файлы интерфейса и тестов остаются в рабочей папке.

```bash
git switch main
git pull --ff-only origin main
git switch -c feature/swing-and-tests
git add src/main/java/rescuehub/controller src/main/java/rescuehub/view src/main/java/rescuehub/Main.java
git commit -m "Build Swing screens and MVC controllers"
git add src/test TEST_REPORT.md DEFENSE.md GITHUB_GUIDE.md
git commit -m "Add JUnit tests and verification guides"
git push -u origin feature/swing-and-tests
```

Теперь выполните `mvn test` (или Maven → Lifecycle → test в IDEA) и ручные проверки. Запишите фактические результаты в TEST_REPORT.md. При изменениях создайте дополнительный коммит: `git add TEST_REPORT.md` и `git commit -m "Record local verification results"`, затем `git push`.

Создайте второй PR: base main, compare feature/swing-and-tests; название «Swing интерфейс и тестирование». Укажите проверенные сценарии и ссылки `Closes #3`, `Closes #4` (сверьте номера). После проверки выполните обычный Merge pull request. Затем:

```bash
git switch main
git pull --ff-only origin main
git status
git log --oneline --all --graph
git ls-files
```

Проверьте, что `data/rescue_hub.db` не входит в список отслеживаемых файлов. В GitHub должны быть минимум 6 коммитов, две feature-ветки, два закрытых/слитых PR и четыре Issues. Дайте преподавателю ссылку на репозиторий. Не утверждайте, что проверки выполнены, если их ещё не запускали.
