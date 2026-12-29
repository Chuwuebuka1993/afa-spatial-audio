#include "playback_queue.h"

#include <cstdlib>
#include <iostream>

using afa::audio::DualPlaylistQueue;
using afa::audio::PlaylistId;
using afa::audio::RepeatMode;

#define CHECK(condition) do { if (!(condition)) { \
  std::cerr << "FAIL: " #condition " at line " << __LINE__ << '\\n'; \
  return EXIT_FAILURE; } } while (false)

int main() {
  DualPlaylistQueue queue;
  queue.setTracks(PlaylistId::A, {"a1", "a2", "a3"});
  queue.setTracks(PlaylistId::B, {"b1", "b2"});
  CHECK(queue.currentTrack() != nullptr && *queue.currentTrack() == "a1");

  CHECK(queue.advance() && *queue.currentTrack() == "a2");
  CHECK(queue.advance() && *queue.currentTrack() == "a3");
  CHECK(!queue.advance());  // list order, no repeat

  queue.setRepeatMode(RepeatMode::One);
  CHECK(queue.advance() && *queue.currentTrack() == "a3");
  CHECK(queue.previous() && *queue.currentTrack() == "a2");

  queue.setRepeatMode(RepeatMode::All);
  CHECK(queue.selectTrack(2));
  CHECK(queue.advance() && *queue.currentTrack() == "a1");
  CHECK(queue.previous() && *queue.currentTrack() == "a3");

  queue.selectPlaylist(PlaylistId::B);
  CHECK(*queue.currentTrack() == "b1");
  CHECK(queue.advance() && *queue.currentTrack() == "b2");
  CHECK(queue.advance() && *queue.currentTrack() == "b1");
  CHECK(!queue.selectTrack(2));

  queue.setShuffle(true, 42);
  CHECK(queue.shuffleEnabled());
  CHECK(queue.setShuffleOrder({1, 0}));
  CHECK(queue.selectTrack(1));
  CHECK(queue.advance() && *queue.currentTrack() == "b1");
  CHECK(!queue.setShuffleOrder({0, 0}));

  queue.setTracks(PlaylistId::B, {});
  CHECK(queue.currentTrack() == nullptr);
  CHECK(!queue.advance());

  std::cout << "PASS: dual playlists, list order, repeat-one, repeat-all, previous/next, shuffle order and empty queues\\n";
  return EXIT_SUCCESS;
}
