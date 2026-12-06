import Foundation

/// One streaming service: where it ingests, what it accepts, and where the user finds a key.
///
/// The service names below are preset content, never a branch condition. Every service fact lives
/// in this one table (sources and dates in `docs/streaming/services.md`), so a service change
/// needs no change anywhere else.
public struct StreamServicePreset: Hashable, Sendable, Identifiable {
    public enum Aspect: Hashable, Sendable {
        case landscape16x9
        case portrait9x16
    }

    public var id: String
    public var displayName: String
    /// The fixed ingest address, or `nil` when the user enters it.
    public var serverURL: String?
    /// The user enters the server address, because the service issues it with the key.
    public var requiresServerEntry: Bool
    /// The most the service accepts, or `nil` for no stated cap.
    public var maxVideoBitrateBps: Int?
    public var aspect: Aspect
    /// One plain sentence on where to find the stream key.
    public var keyHint: String
    /// The entered server may be plain `rtmp://` (unencrypted). Only the Custom server allows it;
    /// every service preset is `rtmps://`.
    public var allowsPlainRTMP: Bool

    public init(
        id: String, displayName: String, serverURL: String?, requiresServerEntry: Bool,
        maxVideoBitrateBps: Int?, aspect: Aspect, keyHint: String, allowsPlainRTMP: Bool = false
    ) {
        self.id = id
        self.displayName = displayName
        self.serverURL = serverURL
        self.requiresServerEntry = requiresServerEntry
        self.maxVideoBitrateBps = maxVideoBitrateBps
        self.aspect = aspect
        self.keyHint = keyHint
        self.allowsPlainRTMP = allowsPlainRTMP
    }
}

public extension StreamServicePreset {
    /// The services with a preset, in the order a picker shows them. `custom` follows them.
    static let all: [StreamServicePreset] = [
        StreamServicePreset(
            id: "twitch", displayName: "Twitch",
            serverURL: "rtmps://ingest.global-contribute.live-video.net/app", requiresServerEntry: false,
            maxVideoBitrateBps: 6_000_000, aspect: .landscape16x9,
            keyHint: "在 Twitch 中打开 Creator Dashboard，依次进入 Settings、Stream，然后复制 Primary Stream key。"),
        StreamServicePreset(
            id: "youtube", displayName: "YouTube",
            serverURL: "rtmps://a.rtmps.youtube.com/live2", requiresServerEntry: false,
            maxVideoBitrateBps: nil, aspect: .landscape16x9,
            keyHint: "在 YouTube Studio 中选择“创建”→“开始直播”，进入“直播”标签页后复制直播密钥。"),
        StreamServicePreset(
            id: "facebook", displayName: "Facebook",
            serverURL: "rtmps://rtmp-api.facebook.com:443/rtmp/", requiresServerEntry: false,
            maxVideoBitrateBps: 6_000_000, aspect: .landscape16x9,
            keyHint: "在 Facebook Live Producer 中选择“直播软件”，然后复制直播密钥。"),
        StreamServicePreset(
            id: "instagram", displayName: "Instagram",
            serverURL: nil, requiresServerEntry: true,
            maxVideoBitrateBps: 6_000_000, aspect: .portrait9x16,
            keyHint: "在 instagram.com 中选择“创建”→“直播”，复制直播地址和直播密钥；两者每次都会变化。"),
    ]

    /// Any other server: the user enters the address and the key. It may be plain `rtmp://`
    /// (owner, 2026-11-20), which the setup page and the go-live confirmation flag as unencrypted.
    static let custom = StreamServicePreset(
        id: "custom", displayName: "自定义服务器",
        serverURL: nil, requiresServerEntry: true,
        maxVideoBitrateBps: nil, aspect: .landscape16x9,
        keyHint: "直播平台会同时显示服务器地址和直播密钥，请将两者分别粘贴。 "
            + "TikTok LIVE 请复制其“直播软件”页面显示的服务器地址和直播密钥。",
        allowsPlainRTMP: true)
}
