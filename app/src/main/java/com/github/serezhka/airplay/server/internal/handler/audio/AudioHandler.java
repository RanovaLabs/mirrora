package com.github.serezhka.airplay.server.internal.handler.audio;

import com.github.serezhka.airplay.protocol.FairPlaySession;
import com.github.serezhka.airplay.server.Playback;
import com.github.serezhka.airplay.server.internal.packet.AudioPacket;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;

@Slf4j
public class AudioHandler extends ChannelInboundHandlerAdapter {

    private final FairPlaySession airPlay;
    private final Playback dataConsumer;
    private final AudioJitterBuffer jitter;
    private long lostTotal;

    public AudioHandler(FairPlaySession airPlay, Playback dataConsumer) {
        this.airPlay = airPlay;
        this.dataConsumer = dataConsumer;
        this.jitter = new AudioJitterBuffer(new AudioJitterBuffer.Sink() {
            @Override
            public void onPacket(Object packet) {
                play((AudioPacket) packet);
            }

            @Override
            public void onLost(int count) {
                lostTotal += count;
                log.info("Audio: {} packet(s) lost, filling the gap ({} lost this stream)", count, lostTotal);
                dataConsumer.onAudioLoss(count);
            }
        });
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        AudioPacket packet = (AudioPacket) msg;
        jitter.push(packet.getSequenceNumber(), packet);
    }

    private void play(AudioPacket packet) {
        try {
            airPlay.decryptAudio(packet.getEncodedAudio(), packet.getEncodedAudioSize());
            dataConsumer.onAudio(Arrays.copyOfRange(packet.getEncodedAudio(), 0, packet.getEncodedAudioSize()));
        } catch (Exception e) {
            log.warn("Dropping an audio packet that failed to decrypt", e);
        }
    }
}
