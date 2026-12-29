#pragma once

#include <algorithm>
#include <cstddef>
#include <cstdint>
#include <random>
#include <string>
#include <utility>
#include <vector>

namespace afa::audio {

enum class PlaylistId { A, B };
enum class RepeatMode { Off, One, All };

// Deterministic queue/state model. Decoding and PCM output remain the job of
// the Android media source + Oboe render pipeline, not this class.
class DualPlaylistQueue {
 public:
  void setTracks(PlaylistId id, std::vector<std::string> tracks) {
    auto& target = list(id);
    target = std::move(tracks);
    if (active_ == id) {
      index_ = target.empty() ? 0 : std::min(index_, target.size() - 1);
      rebuildOrder();
    }
  }

  const std::vector<std::string>& tracks(PlaylistId id) const { return list(id); }
  PlaylistId activePlaylist() const { return active_; }
  RepeatMode repeatMode() const { return repeat_; }
  bool shuffleEnabled() const { return shuffle_; }
  std::size_t currentIndex() const { return index_; }

  const std::string* currentTrack() const {
    const auto& active = list(active_);
    return active.empty() || index_ >= active.size() ? nullptr : &active[index_];
  }

  void selectPlaylist(PlaylistId id) {
    active_ = id;
    index_ = 0;
    rebuildOrder();
  }

  void setRepeatMode(RepeatMode mode) { repeat_ = mode; }

  void setShuffle(bool enabled, std::uint32_t seed = 0xAFAu) {
    shuffle_ = enabled;
    shuffleSeed_ = seed;
    rebuildOrder();
  }

  // Supplying an explicit permutation makes shuffle behavior testable and
  // lets the UI persist a queue order. Invalid permutations are ignored.
  bool setShuffleOrder(const std::vector<std::size_t>& order) {
    const auto count = list(active_).size();
    if (order.size() != count) return false;
    std::vector<bool> seen(count, false);
    for (const auto item : order) {
      if (item >= count || seen[item]) return false;
      seen[item] = true;
    }
    order_ = order;
    return true;
  }

  // Moves to the next item when a track ends. Returns false at the end when
  // RepeatMode::Off is active; RepeatMode::One holds the current track.
  bool advance() {
    const auto count = list(active_).size();
    if (count == 0) return false;
    if (repeat_ == RepeatMode::One) return true;
    const auto position = orderPosition(index_);
    if (position + 1 < count) {
      index_ = order_[position + 1];
      return true;
    }
    if (repeat_ == RepeatMode::All) {
      index_ = order_.front();
      return true;
    }
    return false;
  }

  bool previous() {
    const auto count = list(active_).size();
    if (count == 0) return false;
    const auto position = orderPosition(index_);
    if (position > 0) {
      index_ = order_[position - 1];
      return true;
    }
    if (repeat_ == RepeatMode::All) {
      index_ = order_.back();
      return true;
    }
    return false;
  }

  bool selectTrack(std::size_t trackIndex) {
    if (trackIndex >= list(active_).size()) return false;
    index_ = trackIndex;
    return true;
  }

 private:
  std::vector<std::string>& list(PlaylistId id) {
    return id == PlaylistId::A ? playlistA_ : playlistB_;
  }
  const std::vector<std::string>& list(PlaylistId id) const {
    return id == PlaylistId::A ? playlistA_ : playlistB_;
  }
  void rebuildOrder() {
    const auto count = list(active_).size();
    order_.resize(count);
    for (std::size_t i = 0; i < count; ++i) order_[i] = i;
    if (shuffle_) {
      std::mt19937 generator(shuffleSeed_);
      std::shuffle(order_.begin(), order_.end(), generator);
    }
  }
  std::size_t orderPosition(std::size_t trackIndex) const {
    const auto found = std::find(order_.begin(), order_.end(), trackIndex);
    return found == order_.end() ? 0 : static_cast<std::size_t>(found - order_.begin());
  }

  std::vector<std::string> playlistA_;
  std::vector<std::string> playlistB_;
  std::vector<std::size_t> order_;
  PlaylistId active_ = PlaylistId::A;
  RepeatMode repeat_ = RepeatMode::Off;
  std::size_t index_ = 0;
  bool shuffle_ = false;
  std::uint32_t shuffleSeed_ = 0xAFAu;
};

}  // namespace afa::audio
