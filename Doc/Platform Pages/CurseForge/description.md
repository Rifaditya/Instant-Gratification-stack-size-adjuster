<p align="center">
  <a href="https://discord.gg/EV99bgAFqb"><img src="https://img.shields.io/badge/Discord-Join_Community-5865F2?style=for-the-badge&amp;logo=discord&amp;logoColor=white" alt="Join Discord"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/fabric-api"><img src="https://img.shields.io/badge/Requires-Fabric_API-blue?style=for-the-badge&amp;logo=fabric" alt="Requires Fabric API"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/dasik-libary"><img src="https://img.shields.io/badge/Requires-Dasik_Library-purple?style=for-the-badge" alt="Requires Dasik Library"></a>
  <img src="https://img.shields.io/badge/Environment-Server_&amp;_Client-success?style=for-the-badge" alt="Server &amp; Client">
  <img src="https://img.shields.io/badge/License-DSRL_v1.0-green?style=for-the-badge" alt="License DSRL v1.0">
  <img src="https://img.shields.io/badge/Minecraft-1.20.1_to_26.3-brightgreen?style=for-the-badge" alt="Minecraft 1.20.1 to 26.3">
</p>
<h2>📦 Stack Size Adjuster</h2>
<blockquote><p><strong>"Unshackle Your Inventory. Configurable Stack Limits with High-Performance Drop Protection &amp; Dynamic Font Scaling."</strong></p></blockquote>
<hr>
<h2>📖 Introduction</h2>
<p>Minecraft's standard 64-item stack ceiling was established over 15 years ago when the game had only a handful of blocks and crafting recipes. In modern survival, building large structures, massive terraforming projects, or sorting large storage rooms turns inventory management into a chore of dozens of chests and endless hauling trips.</p>
<p><strong>Stack Size Adjuster</strong> solves the inventory bottleneck under the <strong>Instant Gratification</strong> design philosophy. It dynamically expands item stack limits server-wide across natural item categories (64-stack items, 16-stack items, and 1-stack items) with real-time network synchronization, client-side auto-scaling numbers, and container drop lag prevention.</p>
<blockquote><p><strong>1 Jar 1 Version Policy:</strong> I build <strong>1 dedicated JAR for each Minecraft version</strong> (e.g. 1.20.1, 1.21.1, 1.21.11, 26.1.2, 26.2, 26.3+). Please download the exact build that matches your Minecraft installation. <strong>Server &amp; Client Architecture:</strong> Install on the server (or singleplayer world) to enable custom stack logic. Clients with the mod installed will benefit from dynamic font auto-scaling in inventory slots and instant GameRule sync!</p></blockquote>
<p>Part of the <strong>Instant Gratification Collection</strong> — mods designed to streamline your gameplay and respect your time.</p>
<hr>
<h2>✨ Features</h2>
<h3>🚀 Category-Based Stack Expansion</h3>
<ul>
  <li><strong>64-Stack Items (Default: 128):</strong> Expands building blocks, ores, ingots, wood, and standard resources up to any integer limit.</li>
  <li><strong>16-Stack Items (Default: 32):</strong> Expands utility items that naturally cap at 16 (ender pearls, snowballs, buckets, signs, eggs) without breaking their identity.</li>
  <li><strong>1-Stack Items (Default: 1):</strong> Kept at 1 by default to ensure tools, weapons, and armor retain standard behavior. Server owners can uncap this category at any time if desired.</li>
  <li><strong>Uncapped Freedom:</strong> Supports stack sizes up to 2,147,483,647 (Integer.MAX_VALUE), adhering to the Freedom Over Anti-Crash design principle.</li>
</ul>
<h3>🛡️ Container Drop Lag Protection</h3>
<ul>
  <li>Breaking a chest containing thousands of items in vanilla would normally spawn hundreds or thousands of individual item entities, creating severe TPS drops or client stutter.</li>
  <li><strong>Cluster Drop System:</strong> Intelligently groups dropped items into a controlled number of item entities per inventory slot (governed by <code>max_drop_entities</code>, default 8), preserving full item quantities while keeping server performance smooth.</li>
</ul>
<h3>🔤 Dynamic Inventory Font Scaling</h3>
<ul>
  <li>Numbers with 3, 4, or more digits (like 128, 999, or 9999) normally overflow outside the 16x16 inventory slot boundary.</li>
  <li>The client-side renderer calculates text width and dynamically scales down high-count numbers so they fit cleanly and legibly inside the item slot.</li>
</ul>
<h3>⚡ Real-Time Network Sync &amp; Container Refresh</h3>
<ul>
  <li>Stack limits synchronize automatically via custom network payloads whenever a player joins or an admin changes GameRules.</li>
  <li>Open container and inventory screens immediately refresh with the updated limits without requiring a server reboot or player relog.</li>
</ul>
<h3>🧩 Addon Ecosystem Compatibility</h3>
<ul>
  <li>Built-in API hooks allow specialized companion mods to register dedicated per-item overrides:</li>
  <li><strong>Potion Stacker Addon:</strong> Stacks drinkable, splash, and lingering potions, water bottles, and stews.</li>
  <li><strong>Stew Stacker Addon:</strong> Stacks mushroom stews, rabbit soups, beetroot soups, and suspicious stews.</li>
</ul>
<hr>
<h2>⚙️ Native GameRules &amp; Configuration</h2>
<p>Stack limits can be adjusted in real time using vanilla GameRules:</p>
<table>
  <thead>
    <tr>
      <th>GameRule Key</th>
      <th>Type</th>
      <th>Default</th>
      <th>Valid Range</th>
      <th>Description</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td><code>stack-size-adjuster:items_64_limit</code></td>
      <td><code>Integer</code></td>
      <td><code>128</code></td>
      <td><code>1 – 2,147,483,647</code></td>
      <td>Maximum stack size for items that naturally stack to 64.</td>
    </tr>
    <tr>
      <td><code>stack-size-adjuster:items_16_limit</code></td>
      <td><code>Integer</code></td>
      <td><code>32</code></td>
      <td><code>1 – 2,147,483,647</code></td>
      <td>Maximum stack size for items that naturally stack to 16.</td>
    </tr>
    <tr>
      <td><code>stack-size-adjuster:items_1_limit</code></td>
      <td><code>Integer</code></td>
      <td><code>1</code></td>
      <td><code>1 – 2,147,483,647</code></td>
      <td>Maximum stack size for items that naturally stack to 1.</td>
    </tr>
    <tr>
      <td><code>stack-size-adjuster:max_drop_entities</code></td>
      <td><code>Integer</code></td>
      <td><code>8</code></td>
      <td><code>1 – 64</code></td>
      <td>Maximum item entities spawned per slot when a container breaks.</td>
    </tr>
  </tbody>
</table>
<h3>🖥️ In-Game Configuration Screen (ModMenu &amp; YACL)</h3>
<p>If <strong>ModMenu</strong> and <strong>YetAnotherConfigLib (YACL)</strong> are installed, you can configure these options directly from the client title screen or mods menu:</p>
<ul>
  <li>Config file: <code>config/stack-size-adjuster.json</code> (acts as baseline defaults for newly generated worlds).</li>
</ul>
<hr>
<h2>☕ Support &amp; Creator Community</h2>
<p>I am an independent solo developer creating lightweight, vanilla-enhancing mods. If Stack Size Adjuster makes your survival experience more enjoyable, consider supporting future development:</p>
<p align="center">
  <a href="https://ko-fi.com/rifaditya"><img src="https://img.shields.io/badge/Ko--fi-Support_on_Ko--fi-F16061?style=for-the-badge&amp;logo=ko-fi&amp;logoColor=white" alt="Support on Ko-fi"></a>
  <a href="https://sociabuzz.com/rifaditya"><img src="https://img.shields.io/badge/SocioBuzz-Support_Creator-00A651?style=for-the-badge" alt="Support on SocioBuzz"></a>
  <a href="https://saweria.co/rifaditya"><img src="https://img.shields.io/badge/Saweria-Support_Local-FFA500?style=for-the-badge" alt="Support on Saweria"></a>
</p>
<blockquote><p><strong>🇮🇩 Indonesian Local Payment Note:</strong> Indonesian supporters can support my work directly via <strong>Saweria</strong> or <strong>SocioBuzz</strong> using <strong>GoPay, OVO, Dana, QRIS, LinkAja</strong>!</p></blockquote>
<p>Join my official Discord community for development updates, test builds, and feedback:</p>
<ul>
  <li>💬 <strong>Discord Community:</strong> <a href="https://discord.gg/EV99bgAFqb">https://discord.gg/EV99bgAFqb</a></li>
</ul>
<hr>
<h2>📜 Metadata &amp; Permissions</h2>
<table>
  <thead>
    <tr>
      <th>Property</th>
      <th>Value</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td><strong>Mod Name</strong></td>
      <td>Stack Size Adjuster</td>
    </tr>
    <tr>
      <td><strong>Namespace / Mod ID</strong></td>
      <td><code>stack-size-adjuster</code></td>
    </tr>
    <tr>
      <td><strong>License</strong></td>
      <td><a href="https://rifaditya.github.io/DSRL/">Dasik Source-on-Request License (DSRL v1.0)</a></td>
    </tr>
    <tr>
      <td><strong>Side Safety</strong></td>
      <td>Server &amp; Client (Network Synchronized)</td>
    </tr>
    <tr>
      <td><strong>Required Dependencies</strong></td>
      <td>Fabric API, Dasik Library</td>
    </tr>
    <tr>
      <td><strong>Optional Dependencies</strong></td>
      <td>ModMenu, YetAnotherConfigLib (YACL)</td>
    </tr>
    <tr>
      <td><strong>Source Code</strong></td>
      <td>Available on direct request via <a href="https://discord.gg/EV99bgAFqb">Discord</a> or email (<code>dasikigaijinn.dev@gmail.com</code>)</td>
    </tr>
    <tr>
      <td><strong>Issue Tracker</strong></td>
      <td><a href="https://discord.gg/EV99bgAFqb">Discord Support</a></td>
    </tr>
  </tbody>
</table>
<blockquote><p><strong>📦 Modpack Permissions &amp; Distribution:</strong><br> You are fully welcome to include this mod in any modpack! The mod file must be downloaded directly through official distribution channels (<strong>Modrinth</strong> or <strong>CurseForge</strong>). Re-uploading or mirroring the JAR to third-party scraper sites or unauthorized launchers is strictly prohibited. <br><br> <strong>⚖️ License &amp; Fork Guidelines (No Zero-Change Re-uploads):</strong><br> This project is open-source under <a href="https://rifaditya.github.io/DSRL/"><strong>DSRL v1.0</strong></a>. You are free to inspect the code, learn from it, and fork it for genuine modifications or substantial feature additions under <strong>DSRL v1.0</strong> with proper attribution.<br> <strong>Straight 1:1 re-uploads, clone forks without meaningful functional additions, or re-publishing identical builds under different project names are strictly forbidden.</strong></p></blockquote>
<hr>
<div align="center">

<strong>Made with ❤️ for the Minecraft community</strong>

*Part of the Instant Gratification Collection*

</div>