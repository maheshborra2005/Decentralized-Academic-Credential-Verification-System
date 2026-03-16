const { ethers } = require("ethers");

async function main() {
    // Connect to Ganache
    const provider = new ethers.JsonRpcProvider("http://127.0.0.1:7545");
    
    // Current contract details
    const contractAddress = "0x59952a300FBe1e41846389516e67Bcc36b1E979f";
    const tuIssuerAddress = "0x397e8B24C444596Ecf7c289BD4014Dd5c8F1b5EE";
    const mitIssuerAddress = "0xBc9EcE0B5097E85ac65181e355E71c954C093BB7";
    const oxfIssuerAddress = "0x9C0bf486A1E14F137D011fF928F770b1fb19a4e5";
    
    // Use the owner's private key (from the original deployment)
    // This should be the first account from your Ganache mnemonic
    const ownerPrivateKey = "0xfb403f8dd4421bf48f6b39a66b628f39f0e2aa02743f2a360206c88666c7f1e4";
    const wallet = new ethers.Wallet(ownerPrivateKey, provider);
    
    console.log("Contract address:", contractAddress);
    console.log("Using owner wallet:", wallet.address);
    
    // Contract ABI
    const contractABI = [
        "function authorizeIssuer(address issuer) external",
        "function isAuthorizedIssuer(address issuer) external view returns (bool)",
        "function owner() external view returns (address)"
    ];
    
    // Connect to contract
    const contract = new ethers.Contract(contractAddress, contractABI, wallet);
    
    try {
        // Verify we're the owner
        const owner = await contract.owner();
        console.log("Contract owner:", owner);
        console.log("Our wallet:", wallet.address);
        
        if (owner.toLowerCase() !== wallet.address.toLowerCase()) {
            console.log("❌ Error: We are not the contract owner!");
            console.log("💡 Need to use the correct owner private key");
            return;
        }
        
        console.log("✅ We are the contract owner!");
        
        // Authorize TU issuer
        console.log("\n🔐 Authorizing TU issuer:", tuIssuerAddress);
        const tuAuthorized = await contract.isAuthorizedIssuer(tuIssuerAddress);
        if (!tuAuthorized) {
            const tuTx = await contract.authorizeIssuer(tuIssuerAddress);
            await tuTx.wait();
            console.log("✅ TU Issuer authorized!");
        } else {
            console.log("✅ TU Issuer already authorized!");
        }
        
        // Authorize MIT issuer
        console.log("\n🔐 Authorizing MIT issuer:", mitIssuerAddress);
        const mitAuthorized = await contract.isAuthorizedIssuer(mitIssuerAddress);
        if (!mitAuthorized) {
            const mitTx = await contract.authorizeIssuer(mitIssuerAddress);
            await mitTx.wait();
            console.log("✅ MIT Issuer authorized!");
        } else {
            console.log("✅ MIT Issuer already authorized!");
        }
        
        // Authorize OXF issuer
        console.log("\n🔐 Authorizing OXF issuer:", oxfIssuerAddress);
        const oxfAuthorized = await contract.isAuthorizedIssuer(oxfIssuerAddress);
        if (!oxfAuthorized) {
            const oxfTx = await contract.authorizeIssuer(oxfIssuerAddress);
            await oxfTx.wait();
            console.log("✅ OXF Issuer authorized!");
        } else {
            console.log("✅ OXF Issuer already authorized!");
        }
        
        console.log("\n🎉 All issuers have been authorized!");
        
    } catch (error) {
        console.error("❌ Error:", error.message);
    }
}

main()
    .then(() => process.exit(0))
    .catch((error) => {
        console.error("❌ Error:", error);
        process.exit(1);
    });