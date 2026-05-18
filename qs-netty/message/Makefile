PROTO_SRCS:= *.proto model/dialog/*.proto
JAVA_GEN=gen/java 
CSHARP_GEN=gen/csharp
JAVA_OUT:=../src/main/java
CSHARP_OUT:="D:\learn-u3d\src\Assets\Modules\NE.Game.Messages\Generated"

all: install 

gen: 
	buf generate 

install: gen
	ruby ./script/copy_dir.rb $(JAVA_GEN) $(JAVA_OUT)
	ruby ./script/copy_dir.rb $(CSHARP_GEN) $(CSHARP_OUT)

.PHONY: gen