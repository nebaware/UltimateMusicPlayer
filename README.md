# Ultimate Music Player

A feature-rich MP3 music player built with Java Swing, offering real-time playback control, playlist management, and an intuitive user interface.

## Features

- **MP3 Playback**: High-quality audio playback using JLayer library
- **Real-time Controls**: Play, pause, stop, next, previous with instant response
- **Progress Tracking**: Visual progress bar with click-to-seek functionality
- **Playlist Management**: Add multiple MP3 files and manage your playlist
- **Shuffle & Repeat**: Toggle shuffle and repeat modes
- **Volume Control**: Adjustable volume slider
- **Artwork Display**: Automatic album artwork detection from file directories
- **Modern UI**: Clean, intuitive interface with emoji-based controls

## Screenshots

![Ultimate Music Player Interface](screenshot.png)

## Requirements

- Java 8 or higher
- JLayer library (jlayer-1.0.1.jar)
- JAudioTagger library (jaudiotagger-3.0.1.jar)

## Installation

1. Clone the repository:
```bash
git clone https://github.com/nebaware/UltimateMusicPlayer.git
cd UltimateMusicPlayer
```

2. Ensure the required JAR files are in the project directory:
   - `jlayer-1.0.1.jar`
   - `jaudiotagger-3.0.1.jar`

3. Compile the Java file:
```bash
javac -cp "jlayer-1.0.1.jar;jaudiotagger-3.0.1.jar" UltimateMusicPlayer.java
```

4. Run the application:
```bash
java -cp ".;jlayer-1.0.1.jar;jaudiotagger-3.0.1.jar" UltimateMusicPlayer
```

## Usage

1. **Adding Music**: Use File → Add MP3 Files to add songs to your playlist
2. **Playing Music**: Double-click any song in the playlist or use the play button
3. **Controls**: 
   - ▶/⏸ Play/Pause
   - ⏹ Stop
   - ⏮/⏭ Previous/Next
   - 🔀 Shuffle toggle
   - 🔁 Repeat toggle
4. **Seeking**: Click anywhere on the progress bar to jump to that position
5. **Volume**: Adjust using the volume slider
6. **Artwork**: Place .jpg or .png files in the same directory as your MP3s for automatic artwork display

## Technical Details

### Architecture
- **Main Class**: `UltimateMusicPlayer` extends JFrame
- **Audio Engine**: Uses JLayer's AdvancedPlayer for MP3 decoding
- **UI Framework**: Java Swing with BorderLayout
- **Threading**: Separate thread for audio playback to prevent UI blocking

### Key Components
- **Playlist**: JList with custom renderer for song display
- **Progress Tracking**: Custom InputStream wrapper for real-time progress
- **Volume Control**: Integration with Java Sound API
- **Artwork**: Automatic image detection and scaling

### Dependencies
- **JLayer**: MP3 decoding and playback
- **JAudioTagger**: Metadata extraction (future enhancement)
- **Java Sound API**: Volume control and audio device management

## File Structure

```
UltimateMusicPlayer/
├── UltimateMusicPlayer.java    # Main application file
├── jlayer-1.0.1.jar           # JLayer library
├── jaudiotagger-3.0.1.jar     # JAudioTagger library
├── README.md                   # This file
└── playlist.txt               # Saved playlist (auto-generated)
```

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/new-feature`)
3. Commit your changes (`git commit -am 'Add new feature'`)
4. Push to the branch (`git push origin feature/new-feature`)
5. Create a Pull Request

## Future Enhancements

- [ ] Equalizer with frequency bands
- [ ] Metadata display (artist, album, duration)
- [ ] Playlist save/load functionality
- [ ] Keyboard shortcuts
- [ ] Dark/Light theme toggle
- [ ] Support for additional audio formats
- [ ] Mini player mode
- [ ] Crossfade between tracks

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Acknowledgments

- JLayer library for MP3 decoding
- Java Swing for the UI framework
- Contributors and testers

## Contact

For questions or suggestions, please open an issue on GitHub.
