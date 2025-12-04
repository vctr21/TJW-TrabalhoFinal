.PHONY: setup run test lint clean

setup:
	mvn -q -e dependency:go-offline

run:
	mvn spring-boot:run

test:
	mvn -q test

lint:
	mvn -q checkstyle:check

clean:
	mvn -q clean
