<template>
    <view>
        <view class="d-flex align-items-center">
            <view class="pr-2">
                <uv-icon name="map" :color="$COLOR.primary"></uv-icon>
            </view>
            <view class="flex-fill">
                <text>{{mapData.address}}</text>
            </view>
            <view class="flex-shrink-0 pl-3" v-if="mapData.latitude && mapData.longitude">
                <uv-button type="primary" text="导航" size="small" @click="openLocation(mapData)"></uv-button>
            </view>
        </view>
        <view class="mt-2" v-if="mapData.latitude && mapData.longitude">
            <map :latitude="mapData.latitude" :longitude="mapData.longitude" :markers="covers"
                :style="{width: '100%', height: '150px'}" @touchmove.stop></map>
        </view>
    </view>
</template>

<script>
    export default {
        props: {
            mapData: {
                type: Object,
                default () {
                    return {}
                }
            }
        },
        data() {
            return {

            }
        },
        computed: {
            covers() {
                let latitude = this.mapData.latitude;
                let longitude = this.mapData.longitude;
                let iconPath = this.$FILTER.staticFilter('images/marker_icon.png');
                let markers = [{
                    id: 1,
                    width: 24,
                    height: 24,
                    latitude: latitude,
                    longitude: longitude,
                    iconPath: iconPath
                }]
                return markers
            }
        },
        methods: {
            // 导航
            openLocation(mapData) {
                // #ifdef H5
                window.location.href = "https://apis.map.qq.com/uri/v1/marker?marker=coord:" + mapData.latitude + "," +
                    mapData.longitude + ";title:" + mapData.name + ";addr:" + mapData.address;
                // #endif
                // #ifndef H5
                uni.openLocation({
                    latitude: mapData.latitude,
                    longitude: mapData.longitude,
                    name: mapData.name,
                    address: mapData.address,
                    success: function(res) {
                        console.log('success');
                    },
                    fail: function(err) {
                        console.log(err);
                    }
                })
                // #endif
            }
        }
    };
</script>

<style scoped lang="scss">

</style>