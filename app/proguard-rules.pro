# R8 rules for Mirrora. Only the reflection that the app and its libraries really use is kept,
# so the rest of the code can be shrunk and obfuscated.

# Readable crash reports (Play deobfuscates with the mapping bundled in the AAB).
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Netty resolves handler message types from generic signatures (TypeParameterMatcher) and checks
# @ChannelHandler.Sharable at runtime.
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*
-keep @interface io.netty.channel.ChannelHandler$Sharable
# Netty checks @Sharable (an @Inherited annotation) on handler classes at runtime; full mode
# would strip it from classes that aren't kept, e.g. ChannelInitializer.
-keep,allowobfuscation,allowshrinking @io.netty.channel.ChannelHandler$Sharable class *
-keep,allowobfuscation,allowshrinking class * extends io.netty.channel.ChannelInitializer
# R8 full mode drops generic signatures from classes that aren't kept, so keep (but still
# obfuscate and shrink) Netty's TypeParameterMatcher base classes and everything extending them.
-keep,allowobfuscation,allowshrinking class io.netty.channel.SimpleChannelInboundHandler
-keep,allowobfuscation,allowshrinking class * extends io.netty.channel.SimpleChannelInboundHandler
-keep,allowobfuscation,allowshrinking class io.netty.channel.SimpleUserEventChannelHandler
-keep,allowobfuscation,allowshrinking class * extends io.netty.channel.SimpleUserEventChannelHandler
-keep,allowobfuscation,allowshrinking class io.netty.handler.codec.MessageToMessageDecoder
-keep,allowobfuscation,allowshrinking class * extends io.netty.handler.codec.MessageToMessageDecoder
-keep,allowobfuscation,allowshrinking class io.netty.handler.codec.MessageToMessageEncoder
-keep,allowobfuscation,allowshrinking class * extends io.netty.handler.codec.MessageToMessageEncoder
-keep,allowobfuscation,allowshrinking class io.netty.handler.codec.MessageToMessageCodec
-keep,allowobfuscation,allowshrinking class * extends io.netty.handler.codec.MessageToMessageCodec
-keep,allowobfuscation,allowshrinking class io.netty.handler.codec.MessageToByteEncoder
-keep,allowobfuscation,allowshrinking class * extends io.netty.handler.codec.MessageToByteEncoder
-keep,allowobfuscation,allowshrinking class io.netty.handler.codec.ByteToMessageCodec
-keep,allowobfuscation,allowshrinking class * extends io.netty.handler.codec.ByteToMessageCodec
-keep,allowobfuscation,allowshrinking class io.netty.handler.codec.MessageAggregator
-keep,allowobfuscation,allowshrinking class * extends io.netty.handler.codec.MessageAggregator

# Netty's Atomic*FieldUpdaters and JCTools' Unsafe offsets look fields up by name.
-keepclassmembernames class io.netty.** { volatile <fields>; }
-keepclassmembernames class io.netty.util.internal.shaded.org.jctools.** { <fields>; }

# ResourceLeakDetector.addExclusions(...) checks these methods exist by name at class init.
-keepclassmembers class io.netty.util.ReferenceCountUtil { *** touch(...); }
-keepclassmembers class io.netty.buffer.AbstractByteBufAllocator { *** toLeakAwareBuffer(...); }
-keepclassmembers class io.netty.buffer.AdvancedLeakAware*ByteBuf {
    *** touch(...);
    *** recordLeakNonRefCountingOperation(...);
}

# Channels are created reflectively from the class passed to bootstrap.channel(...).
-keepclassmembers class io.netty.channel.socket.nio.** { <init>(); }

# ChannelHandlerMask probes handler methods by name to find @Skip-able ones.
-keepclassmembernames class * implements io.netty.channel.ChannelHandler { public <methods>; }

# curve25519-java picks its provider with Class.forName.
-keep class org.whispersystems.curve25519.** { *; }

# EdDSA is used directly, but its provider registers implementation classes by name.
-keep class net.i2p.crypto.eddsa.** { *; }

# SLF4J finds its binding through ServiceLoader (META-INF/services).
-keep class com.ranovalabs.mirror.logging.LogcatServiceProvider { <init>(); }

# Optional dependencies referenced by libraries but not shipped.
-dontwarn io.netty.**
-dontwarn org.slf4j.**
-dontwarn com.dd.plist.**
-dontwarn javax.jmdns.**
-dontwarn io.lindstrom.m3u8.**
-dontwarn javax.annotation.**
-dontwarn org.immutables.**
-dontwarn reactor.blockhound.**
-dontwarn org.apache.log4j.**
-dontwarn org.apache.logging.log4j.**
-dontwarn org.eclipse.jetty.**
-dontwarn org.conscrypt.**
-dontwarn com.aayushatharva.brotli4j.**
-dontwarn com.github.luben.zstd.**
-dontwarn com.jcraft.jzlib.**
-dontwarn com.ning.compress.**
-dontwarn lzma.sdk.**
-dontwarn net.jpountz.**
-dontwarn com.google.protobuf.**
-dontwarn org.jboss.marshalling.**
-dontwarn sun.security.**
-dontwarn sun.misc.**
