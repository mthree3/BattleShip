JAVAC := javac
JAVA := java
SRC_DIR := src
OUT_DIR := out

.PHONY: build run clean

build:
	mkdir -p $(OUT_DIR)
	$(JAVAC) -d $(OUT_DIR) $(SRC_DIR)/*.java

run: build
	$(JAVA) -cp $(OUT_DIR) Main

clean:
	rm -rf $(OUT_DIR)