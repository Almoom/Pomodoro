# Pomodoro

Настольный Pomodoro-таймер на Java Swing.

## Структура

- `pomodoro.domain` — режимы и правила таймера без зависимости от Swing.
- `pomodoro.application` — команды таймера и снимок его состояния.
- `pomodoro.presentation` — Swing-интерфейс и точка входа.

## Запуск из PowerShell

Нужен JDK с командами `javac` и `java` в `PATH`.

```powershell
$classes = "out"
New-Item -ItemType Directory -Force $classes | Out-Null
$sources = Get-ChildItem src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -d $classes $sources
java -cp $classes pomodoro.presentation.Main
```

## Тесты

Для запуска автоматических тестов нужен JDK 17 и Maven:

```powershell
mvn test
```
