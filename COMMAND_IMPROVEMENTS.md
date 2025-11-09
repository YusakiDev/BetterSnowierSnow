# Command System Improvements

## Overview
The reload command has been completely redesigned with proper permissions, better UX, and security in mind.

---

## ✅ What Changed

### **Before:**
```
/reload  (or /r)
```
- ❌ No permission check - any player could use it
- ❌ No feedback message
- ❌ Generic command name that could conflict with other plugins
- ❌ Tab completion visible to everyone

### **After:**
```
/bettersnow reload  (or /bss reload)
```
- ✅ Permission required: `bettersnowiersnow.admin`
- ✅ Clear feedback messages with color-coded status
- ✅ Plugin-specific command namespace
- ✅ Tab completion only for permitted users
- ✅ Help system with command listing
- ✅ Error handling with detailed messages

---

## 🎮 Usage

### **Reload Configuration:**
```
/bettersnow reload
/bss reload
```

**Success Output:**
```
[BetterSnowierSnow] Configuration reloaded successfully!
```

**Error Output:**
```
[BetterSnowierSnow] Error reloading configuration: <error message>
```

### **Get Help:**
```
/bettersnow
/bss
```

**Output:**
```
[BetterSnowierSnow] Available commands:
  /bettersnow reload - Reload the configuration
  Aliases: /bss
```

### **No Permission:**
```
[BetterSnowierSnow] You don't have permission to use this command!
```

---

## 🔐 Permissions

### **bettersnowiersnow.admin**
- **Description:** Allows access to BetterSnowierSnow admin commands
- **Default:** `op` (server operators only)
- **Grants access to:**
  - `/bettersnow reload`
  - `/bss reload`
  - Tab completion for commands

### **Granting Permission:**

**LuckPerms:**
```
/lp user <username> permission set bettersnowiersnow.admin true
/lp group <group> permission set bettersnowiersnow.admin true
```

**PermissionsEx:**
```
/pex user <username> add bettersnowiersnow.admin
/pex group <group> add bettersnowiersnow.admin
```

**GroupManager:**
```
/manuaddp <username> bettersnowiersnow.admin
/mangaddp <group> bettersnowiersnow.admin
```

---

## 🛡️ Security Features

### **1. Permission Enforcement**
- Command execution blocked without `bettersnowiersnow.admin`
- Custom permission denied message
- Double-checked in both command handler and plugin.yml

### **2. Tab Completion Protection**
```java
if (!sender.hasPermission(PERMISSION)) {
    return Collections.emptyList();
}
```
Players without permission see no tab completions, hiding command structure.

### **3. Input Validation**
- Validates subcommand arguments
- Provides helpful error messages for invalid input
- Graceful error handling with try-catch

---

## 🎨 User Experience Improvements

### **Color-Coded Messages**
- **Plugin Prefix:** `[Dark Aqua]BetterSnowierSnow[/Dark Aqua]`
- **Success:** Green text
- **Errors:** Red text
- **Info:** Yellow/Gray text
- **Commands:** Aqua text

### **Smart Tab Completion**
- Type `/bettersnow ` + TAB → Shows `reload`
- Type `/bettersnow r` + TAB → Autocompletes to `reload`
- No permission = no suggestions

### **Helpful Feedback**
Every action provides clear feedback:
- ✅ Success confirmations
- ❌ Error messages with details
- ℹ️ Help text when needed
- 🚫 Permission denials

---

## 📝 Technical Details

### **Command Registration (BetterSnowierSnow.java)**
```java
ReloadCommand reloadCommand = new ReloadCommand();
Objects.requireNonNull(this.getCommand("bettersnow")).setExecutor(reloadCommand);
Objects.requireNonNull(this.getCommand("bettersnow")).setTabCompleter(reloadCommand);
```

### **Plugin.yml Configuration**
```yaml
commands:
  bettersnow:
    description: Main command for BetterSnowierSnow
    usage: /<command> reload
    aliases: [bss]
    permission: bettersnowiersnow.admin
    permission-message: §cYou don't have permission to use this command!

permissions:
  bettersnowiersnow.admin:
    description: Allows access to BetterSnowierSnow admin commands
    default: op
```

### **Command Handler Architecture**
- `implements CommandExecutor` - Handles command execution
- `implements TabCompleter` - Handles tab completion
- Subcommand-based architecture (easily extensible for future commands)
- Separate methods for each subcommand
- Central help system

---

## 🚀 Future Extensibility

The new command structure is designed to easily add more subcommands:

```java
switch (subCommand) {
    case "reload":
        handleReload(sender);
        break;
    case "info":  // Future command
        handleInfo(sender);
        break;
    case "stats":  // Future command
        handleStats(sender);
        break;
    // ... more commands
}
```

### **Potential Future Commands:**
- `/bettersnow info` - Display plugin information
- `/bettersnow stats` - Show snow statistics
- `/bettersnow toggle <feature>` - Toggle specific features
- `/bettersnow debug` - Enable/disable debug mode
- `/bettersnow region <add|remove>` - Manage excluded chunks

---

## 📊 Comparison Table

| Feature | Old `/reload` | New `/bettersnow reload` |
|---------|---------------|--------------------------|
| Permission Check | ❌ None | ✅ `bettersnowiersnow.admin` |
| Feedback Message | ❌ Silent | ✅ Colored status messages |
| Tab Completion Protection | ❌ Visible to all | ✅ Permission-based |
| Help System | ❌ None | ✅ Built-in help |
| Error Handling | ❌ Basic | ✅ Try-catch with details |
| Namespace Collision Risk | ⚠️ High (`/r` conflicts) | ✅ Low (plugin-specific) |
| Alias Support | ✅ `/r` | ✅ `/bss` |
| Extensibility | ❌ Limited | ✅ Subcommand architecture |

---

## ✅ Benefits Summary

### **For Server Administrators:**
1. **Security:** Only ops/permitted users can reload config
2. **Clarity:** Clear feedback on command success/failure
3. **Safety:** No accidental reloads by regular players
4. **Convenience:** Short alias `/bss` for quick access

### **For Players:**
1. **No Confusion:** Command hidden from non-permitted users
2. **Clear Errors:** Helpful messages if they try without permission

### **For Developers:**
1. **Maintainability:** Clean, organized command structure
2. **Extensibility:** Easy to add new subcommands
3. **Best Practices:** Proper permission handling, tab completion, error handling

---

## 🧪 Testing Checklist

- [x] Command works for ops
- [x] Command blocked for non-ops without permission
- [x] Tab completion works for permitted users
- [x] Tab completion hidden from non-permitted users
- [x] Help message displays correctly
- [x] Success message shows on reload
- [x] Error message shows if reload fails
- [x] Both `/bettersnow` and `/bss` aliases work
- [x] Permission can be granted via permission plugins
- [x] Invalid subcommands show error + help

---

## 📚 Related Files

- `src/main/resources/plugin.yml` - Command definition
- `src/main/java/com/bettersnowiersnow/command/ReloadCommand.java` - Command handler
- `src/main/java/com/bettersnowiersnow/BetterSnowierSnow.java` - Command registration

---

**Migration Status:** ✅ Complete  
**Build Status:** ✅ Successful  
**Backward Compatibility:** ⚠️ Breaking change (old `/reload` removed, use `/bettersnow reload`)
